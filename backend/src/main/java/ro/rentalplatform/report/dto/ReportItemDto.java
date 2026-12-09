package ro.rentalplatform.report.dto;

import ro.rentalplatform.report.domain.ReportReason;
import ro.rentalplatform.report.domain.ReportStatus;

import java.time.Instant;

/** Un raport individual afișat adminului, fără datele personale ale celui care a raportat (RAP-08). */
public record ReportItemDto(
        ReportReason reason,
        String comment,
        Instant createdAt,
        ReportStatus status
) {
}
