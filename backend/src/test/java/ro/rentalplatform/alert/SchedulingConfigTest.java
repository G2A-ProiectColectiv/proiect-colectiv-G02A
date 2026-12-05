package ro.rentalplatform.alert;

import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.core.SimpleLock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.test.context.TestPropertySource;
import ro.rentalplatform.AbstractIntegrationTest;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Aplicația pornește cu joburile programate active (în celelalte teste sunt oprite), iar blocarea din baza de
 * date (tabela {@code shedlock}) face ca doar o instanță să ruleze un job (ALERT-10).
 */
@TestPropertySource(properties = "app.scheduling.enabled=true")
class SchedulingConfigTest extends AbstractIntegrationTest {

    @Autowired
    private LockProvider lockProvider;

    @Autowired
    @Qualifier("taskScheduler")
    private ThreadPoolTaskScheduler taskScheduler;

    @Test
    void secondInstanceCannotTakeALockThatIsAlreadyHeld() {
        LockConfiguration lock = new LockConfiguration(Instant.now(), "alert-test-job", Duration.ofMinutes(5),
                Duration.ZERO);

        Optional<SimpleLock> first = lockProvider.lock(lock);
        Optional<SimpleLock> second = lockProvider.lock(lock);

        assertTrue(first.isPresent(), "prima instanță primește blocarea");
        assertTrue(second.isEmpty(), "a doua instanță nu rulează jobul în același timp");
        first.get().unlock();
        assertTrue(lockProvider.lock(lock).isPresent(), "după eliberare, blocarea se poate lua din nou");
    }

    @Test
    void jobsRunOnTheirOwnSchedulerNotOnTheWebSocketHeartbeatThread() {
        assertTrue(taskScheduler.getThreadNamePrefix().startsWith("scheduled-"));
    }
}
