package ro.rentalplatform.report.domain;

/** Motivele disponibile la raportarea unui anunț sau a unei cereri (RAP-02). */
public enum ReportReason {
    FAKE_OR_MISLEADING("Anunț fals sau înșelător"),
    SUSPECTED_FRAUD("Suspiciune de fraudă"),
    DUPLICATE("Duplicat"),
    OFFENSIVE("Conținut ofensator"),
    PHOTOS_NOT_MATCHING("Poze care nu corespund"),
    ALREADY_RENTED_OR_UNAVAILABLE("Deja închiriat / indisponibil"),
    OTHER("Altul");

    private final String label;

    ReportReason(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
