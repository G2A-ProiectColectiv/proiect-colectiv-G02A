package ro.rentalplatform.report.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.report.domain.Report;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.dto.CreateReportRequest;
import ro.rentalplatform.report.policy.DailyReportLimiter;
import ro.rentalplatform.report.policy.ReportEligibilityPolicy;
import ro.rentalplatform.report.repository.ReportRepository;
import ro.rentalplatform.report.target.ReportTarget;
import ro.rentalplatform.report.target.ReportTargetResolver;
import ro.rentalplatform.security.CurrentUserProvider;

import java.time.Clock;
import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    private static final String DUPLICATE_MESSAGE = "Ai trimis deja un raport deschis pentru acest element.";

    private final ReportRepository reportRepository;
    private final List<ReportTargetResolver> targetResolvers;
    private final ReportEligibilityPolicy eligibilityPolicy;
    private final DailyReportLimiter dailyReportLimiter;
    private final CurrentUserProvider currentUserProvider;
    private final Clock clock;

    public ReportServiceImpl(ReportRepository reportRepository,
                             List<ReportTargetResolver> targetResolvers,
                             ReportEligibilityPolicy eligibilityPolicy,
                             DailyReportLimiter dailyReportLimiter,
                             CurrentUserProvider currentUserProvider,
                             Clock clock) {
        this.reportRepository = reportRepository;
        this.targetResolvers = targetResolvers;
        this.eligibilityPolicy = eligibilityPolicy;
        this.dailyReportLimiter = dailyReportLimiter;
        this.currentUserProvider = currentUserProvider;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void create(CreateReportRequest request) {
        Long reporterId = currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Utilizatorul nu a fost găsit."));

        ReportTarget target = resolveTarget(request.targetType(), request.targetId());
        eligibilityPolicy.validate(target, reporterId);

        if (reportRepository.existsByReporterIdAndTargetTypeAndTargetIdAndStatus(
                reporterId, request.targetType(), request.targetId(), ReportStatus.NEW)) {
            throw new ConflictException(DUPLICATE_MESSAGE);
        }

        dailyReportLimiter.checkAllowed(reporterId);

        Report report = Report.builder()
                .reporterId(reporterId)
                .targetType(request.targetType())
                .targetId(request.targetId())
                .reason(request.reason())
                .comment(blankToNull(request.comment()))
                .status(ReportStatus.NEW)
                .createdAt(clock.instant())
                .build();

        try {
            reportRepository.saveAndFlush(report);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException(DUPLICATE_MESSAGE);
        }
    }

    private ReportTarget resolveTarget(ReportTargetType type, Long targetId) {
        return targetResolvers.stream()
                .filter(resolver -> resolver.supports(type))
                .findFirst()
                .flatMap(resolver -> resolver.resolve(targetId))
                .orElseThrow(() -> new NotFoundException("Elementul raportat nu a fost găsit."));
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
