CREATE TABLE saved_searches (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT NOT NULL,
    name         VARCHAR(100) NOT NULL,
    filters      JSONB NOT NULL,
    sort         VARCHAR(30),
    frequency    VARCHAR(10) NOT NULL DEFAULT 'OFF'
                     CHECK (frequency IN ('INSTANT', 'DAILY', 'WEEKLY', 'OFF')),
    last_seen_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_sent_at TIMESTAMP WITH TIME ZONE,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_saved_searches_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_saved_searches_user ON saved_searches(user_id);
