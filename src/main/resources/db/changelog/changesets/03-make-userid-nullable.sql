-- liquibase formatted sql

-- changeset antigravity:11
-- Делаем user_id опциональным (разрешаем NULL)
ALTER TABLE notes ALTER COLUMN user_id DROP NOT NULL;
