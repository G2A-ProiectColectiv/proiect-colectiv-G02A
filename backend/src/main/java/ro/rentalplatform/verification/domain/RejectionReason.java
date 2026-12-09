package ro.rentalplatform.verification.domain;

/** Motivele predefinite pentru respingerea unei verificări (VER-10). */
public enum RejectionReason {
    ILLEGIBLE("Document ilizibil"),
    DIFFERENT_NAME("Nume diferit față de cont"),
    DIFFERENT_ADDRESS("Adresă diferită față de anunț"),
    EXPIRED_DOCUMENT("Document expirat"),
    OTHER("Altul");

    private final String label;

    RejectionReason(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
