package ro.rentalplatform.report.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.report.repository.ReportRepository;
import ro.rentalplatform.user.service.UserDataCleaner;

/** La ștergerea contului, legătura cu raportorul dispare, dar rapoartele rămân (RAP-13). */
@Component
public class ReportUserDataCleaner implements UserDataCleaner {

    private final ReportRepository reportRepository;

    public ReportUserDataCleaner(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @Override
    @Transactional
    public void cleanUp(Long userId) {
        reportRepository.clearReporterByUserId(userId);
    }
}
