package ro.rentalplatform.report.service;

import ro.rentalplatform.report.domain.ReportTargetType;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

/** Numărătoare izolată a rapoartelor deschise pentru tabelele adminului (RAP-11). */
public interface OpenReportCounter {

    Map<Long, Long> countOpenByTargets(ReportTargetType targetType, Collection<Long> targetIds);

    Set<Long> findTargetIdsWithOpenReports(ReportTargetType targetType);
}
