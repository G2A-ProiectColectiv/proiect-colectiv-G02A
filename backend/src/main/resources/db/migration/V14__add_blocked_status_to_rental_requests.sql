ALTER TABLE rental_requests
    ADD COLUMN block_reason VARCHAR(40),
    ADD COLUMN block_comment VARCHAR(500),
    ADD COLUMN blocked_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN blocked_by BIGINT,
    DROP CONSTRAINT IF EXISTS rental_requests_status_check,
    ADD CONSTRAINT rental_requests_status_check
        CHECK (status IN ('ACTIVE', 'FOUND', 'CLOSED', 'BLOCKED', 'DELETED')),
    ADD CONSTRAINT fk_rental_requests_blocked_by
        FOREIGN KEY (blocked_by) REFERENCES users(id) ON DELETE SET NULL,
    ADD CONSTRAINT chk_rental_requests_block_reason
        CHECK (block_reason IS NULL OR block_reason IN (
            'FAKE_CONTENT', 'DUPLICATE', 'OFFENSIVE', 'PHOTOS_NOT_MATCHING', 'OTHER'
        ));
