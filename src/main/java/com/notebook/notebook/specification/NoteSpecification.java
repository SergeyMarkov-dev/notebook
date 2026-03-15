package com.notebook.notebook.specification;

import com.notebook.notebook.model.Note;
import com.notebook.notebook.model.Tag;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

public class NoteSpecification {

    public static Specification<Note> hasTitle(String title) {
        return (root, query, cb) -> {
            if (title == null || title.trim().isEmpty()) {
                return null;
            }
            String[] words = title.trim().split("\\s+");
            jakarta.persistence.criteria.Predicate[] predicates = new jakarta.persistence.criteria.Predicate[words.length];
            for (int i = 0; i < words.length; i++) {
                predicates[i] = cb.like(cb.lower(root.get("title")), "%" + words[i].toLowerCase() + "%");
            }
            return cb.and(predicates);
        };
    }

    public static Specification<Note> hasContent(String content) {
        return (root, query, cb) -> {
            if (content == null || content.trim().isEmpty()) {
                return null;
            }
            String[] words = content.trim().split("\\s+");
            jakarta.persistence.criteria.Predicate[] predicates = new jakarta.persistence.criteria.Predicate[words.length];
            for (int i = 0; i < words.length; i++) {
                predicates[i] = cb.like(cb.lower(root.get("content")), "%" + words[i].toLowerCase() + "%");
            }
            return cb.and(predicates);
        };
    }

    public static Specification<Note> searchEverywhere(String text) {
        return (root, query, cb) -> {
            if (text == null || text.trim().isEmpty()) {
                return null;
            }
            String[] words = text.trim().split("\\s+");
            jakarta.persistence.criteria.Predicate[] predicates = new jakarta.persistence.criteria.Predicate[words.length];
            for (int i = 0; i < words.length; i++) {
                String pattern = "%" + words[i].toLowerCase() + "%";
                predicates[i] = cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("content")), pattern));
            }
            return cb.and(predicates);
        };
    }

    public static Specification<Note> hasTag(String tagName) {
        return (root, query, cb) -> {
            if (tagName == null)
                return null;
            Join<Note, Tag> tagJoin = root.join("tags");
            return cb.equal(cb.lower(tagJoin.get("name")), tagName.toLowerCase());
        };
    }

    public static Specification<Note> belongsToUserOrNoUser(Long userId) {
        return (root, query, cb) -> {
            if (userId == null) {
                return null;
            }
            return cb.or(
                    cb.equal(root.get("user").get("id"), userId),
                    cb.isNull(root.get("user")));
        };
    }
}
