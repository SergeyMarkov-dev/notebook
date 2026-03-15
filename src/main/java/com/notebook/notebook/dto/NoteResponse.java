package com.notebook.notebook.dto;

import com.notebook.notebook.model.Note;
import com.notebook.notebook.model.Tag;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public record NoteResponse(
        Long id,
        String title,
        String content,
        LocalDateTime createdAt,
        List<String> tags,
        List<String> fileIds,
        List<String> reminders,
        Long userId,
        String username) {
    public static NoteResponse fromEntity(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getCreatedAt(),
                note.getTags().stream().map(Tag::getName).collect(Collectors.toList()),
                note.getFileIds(),
                note.getReminders(),
                note.getUser() != null ? note.getUser().getId() : null,
                note.getUser() != null ? note.getUser().getUsername() : null);
    }
}
