package com.notebook.notebook.dto;

import lombok.Data;
import java.util.List;

@Data
public class NoteRequest {
    private String title;
    private String content;
    private List<String> tags;
    private List<String> fileIds;
    private List<String> reminders;
    private Long userId;
}
