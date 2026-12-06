ALTER TABLE listings
    ADD COLUMN block_reason VARCHAR(40),
    ADD COLUMN block_comment VARCHAR(500),
    ADD COLUMN blocked_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN blocked_by BIGINT,
    DROP CONSTRAINT IF EXISTS listings_status_check,
    ADD CONSTRAINT listings_status_check
        CHECK (status IN ('ACTIVE', 'RENTED', 'UNAVAILABLE', 'BLOCKED', 'DELETED')),
    ADD CONSTRAINT fk_listings_blocked_by
        FOREIGN KEY (blocked_by) REFERENCES users(id) ON DELETE SET NULL,
    ADD CONSTRAINT chk_listings_block_reason
        CHECK (block_reason IS NULL OR block_reason IN (
            'FAKE_CONTENT', 'DUPLICATE', 'OFFENSIVE', 'PHOTOS_NOT_MATCHING', 'OTHER'
        ));
