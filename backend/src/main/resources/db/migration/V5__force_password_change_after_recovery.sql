ALTER TABLE users
    ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX idx_users_force_password_change
    ON users(id) WHERE must_change_password = TRUE;
