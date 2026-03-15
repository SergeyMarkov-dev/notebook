package com.notebook.notebook.service;

import com.notebook.notebook.dto.NoteResponse;
import com.notebook.notebook.feign.FileServiceClient;
import com.notebook.notebook.model.Note;
import com.notebook.notebook.model.Tag;
import com.notebook.notebook.repository.NoteRepository;
import com.notebook.notebook.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NoteService {

    private final NoteRepository noteRepository;
    private final TagRepository tagRepository;
    private final com.notebook.notebook.repository.UserRepository userRepository;
    private final FileServiceClient fileServiceClient;

    @Transactional(readOnly = true)
    @Cacheable(value = "notes")
    public List<NoteResponse> getAllNotes() {
        return noteRepository.findAll().stream()
                .map(NoteResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "notes", key = "#id")
    public NoteResponse getNoteById(Long id) {
        return noteRepository.findById(id)
                .map(NoteResponse::fromEntity)
                .orElseThrow(() -> new RuntimeException("Note not found"));
    }

    @Transactional
    @CacheEvict(value = { "notes", "tags" }, allEntries = true)
    public NoteResponse createNote(String title, String content, List<String> tagNames, Long userId,
            List<MultipartFile> files) {
        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);

        if (userId != null) {
            userRepository.findById(userId).ifPresent(note::setUser);
        }

        java.util.List<String> finalFileIds = new java.util.ArrayList<>();

        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                if (file != null && !file.isEmpty()) {
                    try {
                        String fileId = fileServiceClient.uploadFile(file);
                        log.info("Uploaded file via Feign, received fileId: {}", fileId);
                        finalFileIds.add(fileId);
                    } catch (Exception e) {
                        log.error("Failed to upload file to file-service", e);
                    }
                }
            }
        }

        note.setFileIds(finalFileIds);

        java.util.List<String> finalTagNames = tagNames != null ? new java.util.ArrayList<>(tagNames)
                : new java.util.ArrayList<>();
        if (!finalFileIds.isEmpty() && !finalTagNames.contains("file")) {
            finalTagNames.add("file");
        }

        note.setTags(resolveTags(finalTagNames));

        Note savedNote = noteRepository.save(note);
        return NoteResponse.fromEntity(savedNote);
    }

    @Transactional
    @CacheEvict(value = { "notes", "tags" }, allEntries = true)
    public NoteResponse updateNote(Long id, String title, String content, List<String> tagNames, List<String> fileIds,
            List<String> reminders, Long userId, List<MultipartFile> files) {
        Note existingNote = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        if (title != null)
            existingNote.setTitle(title);
        if (content != null)
            existingNote.setContent(content);

        if (userId != null) {
            userRepository.findById(userId).ifPresent(existingNote::setUser);
        } else {
            existingNote.setUser(null);
        }

        // Start with existing or passed fileIds
        java.util.List<String> finalFileIds = new java.util.ArrayList<>(
                fileIds != null ? fileIds : existingNote.getFileIds());

        // Handle new file uploads
        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                if (file != null && !file.isEmpty()) {
                    try {
                        String newFileId = fileServiceClient.uploadFile(file);
                        log.info("Uploaded new file during update, fileId: {}", newFileId);
                        finalFileIds.add(newFileId);
                    } catch (Exception e) {
                        log.error("Failed to upload file during update", e);
                    }
                }
            }
        }

        existingNote.setFileIds(finalFileIds);

        // Handle Tags and Auto-tagging
        java.util.List<String> finalTagNames = tagNames != null ? new java.util.ArrayList<>(tagNames)
                : new java.util.ArrayList<>();
        if (!finalFileIds.isEmpty() && !finalTagNames.contains("file")) {
            finalTagNames.add("file");
        }

        if (tagNames != null || !finalFileIds.isEmpty()) {
            existingNote.setTags(resolveTags(finalTagNames));
        }

        if (reminders != null)
            existingNote.setReminders(reminders);

        Note updatedNote = noteRepository.save(existingNote);
        return NoteResponse.fromEntity(updatedNote);
    }

    @Transactional
    @CacheEvict(value = { "notes", "tags" }, allEntries = true)
    public void deleteNote(Long id) {
        noteRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "notes", key = "T(java.util.Objects).hash(#query, #type, #tag, #userId, #pageable.pageNumber, #pageable.pageSize)")
    public org.springframework.data.domain.Page<NoteResponse> searchNotes(String query, String type, String tag,
            Long userId, org.springframework.data.domain.Pageable pageable) {
        // Create sort for latest first
        org.springframework.data.domain.Pageable sortedPageable = org.springframework.data.domain.PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                org.springframework.data.domain.Sort.by("createdAt").descending());

        Specification<Note> spec = Specification.where(null);

        if (query != null && !query.isEmpty()) {
            if ("content".equalsIgnoreCase(type)) {
                spec = spec.and(com.notebook.notebook.specification.NoteSpecification.hasContent(query));
            } else if ("full".equalsIgnoreCase(type)) {
                spec = spec.and(com.notebook.notebook.specification.NoteSpecification.searchEverywhere(query));
            } else {
                spec = spec.and(com.notebook.notebook.specification.NoteSpecification.hasTitle(query));
            }
        }

        if (tag != null && !tag.isEmpty()) {
            spec = spec.and(com.notebook.notebook.specification.NoteSpecification.hasTag(tag));
        }

        if (userId != null) {
            spec = spec.and(com.notebook.notebook.specification.NoteSpecification.belongsToUserOrNoUser(userId));
        }

        return noteRepository.findAll(spec, sortedPageable)
                .map(NoteResponse::fromEntity);
    }

    private Set<Tag> resolveTags(List<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        if (tagNames == null || tagNames.isEmpty())
            return tags;

        for (String name : tagNames) {
            String trimmed = name.trim();
            if (trimmed.isEmpty())
                continue;
            Tag tag = tagRepository.findByName(trimmed)
                    .orElseGet(() -> {
                        Tag newTag = new Tag();
                        newTag.setName(trimmed);
                        return tagRepository.save(newTag);
                    });
            tags.add(tag);
        }
        return tags;
    }
}
