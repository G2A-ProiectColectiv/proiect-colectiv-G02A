package ro.rentalplatform.common.domain;

/** Motivele de blocare și de ștergere alese de administrator (PADM-08, PADM-17). */
public enum BlockReason {
    FAKE_CONTENT("Conținut fals"),
    DUPLICATE("Duplicat"),
    OFFENSIVE("Conținut ofensator"),
    PHOTOS_NOT_MATCHING("Poze care nu aparțin anunțului"),
    OTHER("Altul");

    private final String label;

    BlockReason(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
