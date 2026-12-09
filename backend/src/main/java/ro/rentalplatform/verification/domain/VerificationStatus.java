package ro.rentalplatform.verification.domain;

/** Starea unei verificări (VER-12). {@code NOT_SUBMITTED} este folosit doar în DTO-uri, nu persistat. */
public enum VerificationStatus {
    NOT_SUBMITTED,
    PENDING,
    APPROVED,
    REJECTED,
    REVOKED
}
