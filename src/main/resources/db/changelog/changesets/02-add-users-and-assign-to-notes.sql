-- liquibase formatted sql

-- changeset antigravity:6
CREATE SEQUENCE users_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE users (
    id BIGINT PRIMARY KEY DEFAULT nextval('users_seq'),
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- changeset antigravity:7
-- Добавляем user_id в таблицу notes временно как nullable
ALTER TABLE notes ADD COLUMN IF NOT EXISTS user_id BIGINT;

-- changeset antigravity:8
-- Вставляем пользователя Sergey Markov, если ещё не существует
INSERT INTO users (username, email)
VALUES ('sergey.markov', 'orm1@yandex.ru')
ON CONFLICT (email) DO NOTHING;

-- changeset antigravity:9
-- Назначаем всем существующим заметкам user_id = ID пользователя Sergey Markov
UPDATE notes
SET user_id = (SELECT id FROM users WHERE email = 'orm1@yandex.ru')
WHERE user_id IS NULL;

-- changeset antigravity:10
-- Теперь делаем user_id NOT NULL и добавляем внешний ключ
ALTER TABLE notes ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE notes ADD CONSTRAINT fk_notes_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

-- Создаём индекс для производительности
CREATE INDEX idx_notes_user_id ON notes(user_id);