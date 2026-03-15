-- liquibase formatted sql

-- changeset antigravity:1
CREATE SEQUENCE notes_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE notes (
    id BIGINT PRIMARY KEY DEFAULT nextval('notes_seq'),
    title VARCHAR(255) NOT NULL,
    content TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- changeset antigravity:2
CREATE SEQUENCE tags_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE tags (
    id BIGINT PRIMARY KEY DEFAULT nextval('tags_seq'),
    name VARCHAR(255) NOT NULL UNIQUE
);

-- changeset antigravity:3
CREATE TABLE note_tags (
    note_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (note_id, tag_id),
    CONSTRAINT fk_note_tags_note FOREIGN KEY (note_id) REFERENCES notes(id) ON DELETE CASCADE,
    CONSTRAINT fk_note_tags_tag FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
);

-- changeset antigravity:4
CREATE TABLE note_file_ids (
    note_id BIGINT NOT NULL,
    file_id VARCHAR(255),
    CONSTRAINT fk_note_file_ids_note FOREIGN KEY (note_id) REFERENCES notes(id) ON DELETE CASCADE
);

-- changeset antigravity:5
CREATE TABLE note_reminders (
    note_id BIGINT NOT NULL,
    reminder VARCHAR(255),
    CONSTRAINT fk_note_reminders_note FOREIGN KEY (note_id) REFERENCES notes(id) ON DELETE CASCADE
);
