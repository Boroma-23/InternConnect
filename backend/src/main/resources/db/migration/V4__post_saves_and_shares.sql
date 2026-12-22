-- Durable interaction records for Public Space posts.
CREATE TABLE post_saves (
    id BIGSERIAL PRIMARY KEY,
    post_id BIGINT NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_post_saves_post_user UNIQUE (post_id, user_id)
);
CREATE INDEX idx_post_saves_user_created ON post_saves(user_id, created_at DESC);

CREATE TABLE post_shares (
    id BIGSERIAL PRIMARY KEY,
    post_id BIGINT NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_post_shares_post_user UNIQUE (post_id, user_id)
);
CREATE INDEX idx_post_shares_post ON post_shares(post_id);
