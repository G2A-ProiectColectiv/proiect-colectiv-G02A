package ro.rentalplatform.report.dto;

import ro.rentalplatform.report.domain.ReportReason;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;

import java.time.Instant;

/** Un rând din lista grupată de rapoarte pentru administrator (RAP-07). */
public record AdminReportGroupDto(
        ReportTargetType targetType,
        Long targetId,
        String title,
        long openCount,
        ReportReason topReason,
        Instant lastReportAt,
        ReportStatus status
) {
}
