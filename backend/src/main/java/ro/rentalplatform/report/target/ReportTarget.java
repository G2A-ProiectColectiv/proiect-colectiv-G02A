package ro.rentalplatform.report.target;

/** Date minimale despre elementul raportat, rezolvate prin interfața modulului proprietar. */
public record ReportTarget(
        Long id,
        Long ownerId,
        String title,
        String status,
        boolean active,
        boolean deleted
) {
}
