-- Tabelele modulului de verificare a identității și proprietății (VER-01…VER-18)
CREATE TABLE verification_requests (
    id                      BIGSERIAL PRIMARY KEY,
    user_id                 BIGINT NOT NULL,
    listing_id              BIGINT,
    type                    VARCHAR(20) NOT NULL CHECK (type IN ('IDENTITY', 'PROPERTY')),
    status                  VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'REVOKED')),
    rejection_reason        VARCHAR(40) CHECK (rejection_reason IS NULL OR rejection_reason IN (
        'ILLEGIBLE', 'DIFFERENT_NAME', 'DIFFERENT_ADDRESS', 'EXPIRED_DOCUMENT', 'OTHER'
    )),
    admin_comment           VARCHAR(500),
    cadastral_number        VARCHAR(100),
    consent_given_at        TIMESTAMP WITH TIME ZONE,
    decided_by              BIGINT,
    decided_at              TIMESTAMP WITH TIME ZONE,
    expires_at              TIMESTAMP WITH TIME ZONE,
    expiry_warning_sent_at  TIMESTAMP WITH TIME ZONE,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_verification_requests_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_verification_requests_listing
        FOREIGN KEY (listing_id) REFERENCES listings(id) ON DELETE SET NULL,
    CONSTRAINT fk_verification_requests_decided_by
        FOREIGN KEY (decided_by) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_verification_requests_user_type ON verification_requests (user_id, type, created_at DESC);
CREATE INDEX idx_verification_requests_status_created ON verification_requests (status, created_at ASC);
CREATE INDEX idx_verification_requests_listing ON verification_requests (listing_id, created_at DESC);

CREATE TABLE verification_documents (
    id           BIGSERIAL PRIMARY KEY,
    request_id   BIGINT NOT NULL,
    kind         VARCHAR(30) NOT NULL CHECK (kind IN ('ID_FRONT', 'ID_BACK', 'LAND_REGISTRY')),
    content_type VARCHAR(100) NOT NULL,
    storage_ref  VARCHAR(255) NOT NULL,
    expires_at   TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT fk_verification_documents_request
        FOREIGN KEY (request_id) REFERENCES verification_requests(id) ON DELETE CASCADE
);

CREATE INDEX idx_verification_documents_expires_at ON verification_documents (expires_at);

CREATE TABLE verification_audit (
    id         BIGSERIAL PRIMARY KEY,
    request_id BIGINT NOT NULL,
    actor_id   BIGINT,
    action     VARCHAR(30) NOT NULL CHECK (action IN (
        'SUBMITTED', 'DOCUMENT_VIEWED', 'APPROVED', 'REJECTED',
        'REVOKED', 'AUTO_REVOKED', 'EXPIRED', 'DOCUMENTS_DELETED'
    )),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_verification_audit_request
        FOREIGN KEY (request_id) REFERENCES verification_requests(id) ON DELETE CASCADE,
    CONSTRAINT fk_verification_audit_actor
        FOREIGN KEY (actor_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_verification_audit_request_created ON verification_audit (request_id, created_at ASC, id ASC);
