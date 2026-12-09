package ro.rentalplatform.report.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.repository.ReportRepository;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OpenReportCounterImpl implements OpenReportCounter {

    private final ReportRepository reportRepository;

    public OpenReportCounterImpl(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Long> countOpenByTargets(ReportTargetType targetType, Collection<Long> targetIds) {
        if (targetIds == null || targetIds.isEmpty()) {
            return Map.of();
        }
        List<Object[]> rows = reportRepository.countByTargetTypeAndTargetIdsAndStatus(
                targetType, targetIds, ReportStatus.NEW
        );
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : rows) {
            counts.put((Long) row[0], ((Number) row[1]).longValue());
        }
        return counts;
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Long> findTargetIdsWithOpenReports(ReportTargetType targetType) {
        return reportRepository.findDistinctTargetIdsByTargetTypeAndStatus(targetType, ReportStatus.NEW);
    }
}
