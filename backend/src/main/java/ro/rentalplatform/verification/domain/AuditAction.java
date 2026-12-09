package ro.rentalplatform.verification.domain;

/** Acțiunile înregistrate în istoricul verificării (VER-04, VER-16). */
public enum AuditAction {
    SUBMITTED,
    DOCUMENT_VIEWED,
    APPROVED,
    REJECTED,
    REVOKED,
    AUTO_REVOKED,
    EXPIRED,
    DOCUMENTS_DELETED
}
