package com.notebook.notebook.repository;

import com.notebook.notebook.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    Optional<Tag> findByName(String name);

    @Query("SELECT DISTINCT t FROM Note n JOIN n.tags t")
    List<Tag> findAllUsedTags();
}
