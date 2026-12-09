-- Raportările anunțurilor și ale cererilor de închiriere (RAP-01…RAP-14)
CREATE TABLE reports (
    id          BIGSERIAL PRIMARY KEY,
    reporter_id BIGINT,
    target_type VARCHAR(20) NOT NULL CHECK (target_type IN ('LISTING', 'REQUEST')),
    target_id   BIGINT NOT NULL,
    reason      VARCHAR(40) NOT NULL CHECK (reason IN (
        'FAKE_OR_MISLEADING',
        'SUSPECTED_FRAUD',
        'DUPLICATE',
        'OFFENSIVE',
        'PHOTOS_NOT_MATCHING',
        'ALREADY_RENTED_OR_UNAVAILABLE',
        'OTHER'
    )),
    comment     VARCHAR(500),
    status      VARCHAR(20) NOT NULL CHECK (status IN ('NEW', 'RESOLVED', 'REJECTED')),
    admin_note  VARCHAR(500),
    resolved_by BIGINT,
    resolved_at TIMESTAMP WITH TIME ZONE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reports_reporter
        FOREIGN KEY (reporter_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_reports_resolved_by
        FOREIGN KEY (resolved_by) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_reports_target_status ON reports (target_type, target_id, status);
CREATE INDEX idx_reports_reporter_created ON reports (reporter_id, created_at);

-- Un singur raport deschis per utilizator și element (RAP-04)
CREATE UNIQUE INDEX uk_reports_open_reporter_target
    ON reports (reporter_id, target_type, target_id)
    WHERE status = 'NEW' AND reporter_id IS NOT NULL;
