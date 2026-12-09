package ro.rentalplatform.report;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.rentalplatform.report.repository.ReportRepository;
import ro.rentalplatform.report.service.ReportUserDataCleaner;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ReportUserDataCleanerTest {

    @Mock
    private ReportRepository reportRepository;

    @InjectMocks
    private ReportUserDataCleaner cleaner;

    @Test
    void cleanUpAnonymizesReporterWithoutDeletingReports() {
        cleaner.cleanUp(42L);
        verify(reportRepository).clearReporterByUserId(42L);
    }
}
