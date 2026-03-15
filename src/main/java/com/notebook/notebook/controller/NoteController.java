package com.notebook.notebook.controller;

import com.notebook.notebook.dto.NoteRequest;
import com.notebook.notebook.dto.NoteResponse;
import com.notebook.notebook.service.NoteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
@Slf4j
public class NoteController {

    private final NoteService noteService;

    @GetMapping
    public List<NoteResponse> getAllNotes() {
        return noteService.getAllNotes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getNoteById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(noteService.getNoteById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/search")
    public org.springframework.data.domain.Page<NoteResponse> searchNotes(
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "title") String type,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return noteService.searchNotes(query, type, tag, userId,
                org.springframework.data.domain.PageRequest.of(page, size));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public NoteResponse createNote(
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam(value = "tags", required = false) List<String> tags,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestPart(value = "file", required = false) List<MultipartFile> files) {
        return noteService.createNote(title, content, tags, userId, files);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<NoteResponse> updateNote(
            @PathVariable Long id,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam(value = "tags", required = false, defaultValue = "") List<String> tags,
            @RequestParam(value = "fileIds", required = false, defaultValue = "") List<String> fileIds,
            @RequestParam(value = "reminders", required = false, defaultValue = "") List<String> reminders,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestPart(value = "file", required = false) List<MultipartFile> files) {
        try {
            return ResponseEntity
                    .ok(noteService.updateNote(id, title, content, tags, fileIds, reminders, userId, files));
        } catch (RuntimeException e) {
            log.error("Update failed", e);
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<NoteResponse> updateNoteJson(
            @PathVariable Long id,
            @RequestBody NoteRequest request) {
        log.info("AI Agent call: updateNoteJson for id={}, reminders={}", id, request.getReminders());
        try {
            return ResponseEntity.ok(noteService.updateNote(id, request.getTitle(), request.getContent(),
                    request.getTags(), request.getFileIds(), request.getReminders(), request.getUserId(), null));
        } catch (RuntimeException e) {
            log.error("Update JSON failed", e);
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        try {
            noteService.deleteNote(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
