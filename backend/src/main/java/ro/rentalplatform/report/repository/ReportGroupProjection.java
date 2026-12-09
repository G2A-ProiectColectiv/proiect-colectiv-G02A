package ro.rentalplatform.report.repository;

import ro.rentalplatform.report.domain.ReportReason;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;

import java.time.Instant;

/** Un rând din lista grupată de rapoarte pentru admin: un rând per element raportat (RAP-07). */
public interface ReportGroupProjection {

    ReportTargetType getTargetType();

    Long getTargetId();

    long getOpenCount();

    ReportReason getTopReason();

    Instant getLastReportAt();

    ReportStatus getStatus();
}
