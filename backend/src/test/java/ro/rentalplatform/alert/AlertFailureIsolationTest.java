package ro.rentalplatform.alert;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ro.rentalplatform.alert.matching.SavedSearchMatcher;

import java.time.Duration;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

/** ALERT-11: dacă potrivirea alertelor eșuează, anunțul rămâne publicat. */
class AlertFailureIsolationTest extends AlertTestSupport {

    @MockitoBean
    private SavedSearchMatcher matcher;

    @Test
    void listingStaysPublishedWhenMatchingFails() throws Exception {
        when(matcher.findMatching(any())).thenThrow(new IllegalStateException("potrivire căzută"));
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");

        long listing = createListing(landlord, "Cluj-Napoca", "EUR", 400); // 201, altfel testul pică aici

        await().atMost(Duration.ofSeconds(10)).until(() -> mockingDetails(matcher).getInvocations().size() == 1);
        assertEquals("ACTIVE", jdbc.queryForObject("select status from listings where id = ?", String.class, listing));
    }
}
