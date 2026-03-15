package com.notebook.notebook.controller;

import com.notebook.notebook.model.Tag;
import com.notebook.notebook.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagRepository tagRepository;

    @GetMapping
    @Cacheable(value = "tags")
    public List<Tag> getAllTags() {
        return tagRepository.findAllUsedTags();
    }
}
