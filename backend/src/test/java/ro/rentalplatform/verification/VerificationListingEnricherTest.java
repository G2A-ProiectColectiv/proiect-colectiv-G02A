package ro.rentalplatform.verification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.domain.PropertyType;
import ro.rentalplatform.listing.dto.ListingSummaryDto;
import ro.rentalplatform.verification.service.VerificationListingEnricher;
import ro.rentalplatform.verification.service.VerificationStatusProvider;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificationListingEnricherTest {

    @Mock
    private VerificationStatusProvider statusProvider;

    @InjectMocks
    private VerificationListingEnricher enricher;

    @Test
    void enrichesEntirePageInSingleBatchCall() {
        List<ListingSummaryDto> items = List.of(summary(1L), summary(2L), summary(3L));
        when(statusProvider.getListingBadgeStates(List.of(1L, 2L, 3L))).thenReturn(Map.of(
                1L, new VerificationStatusProvider.ListingBadgeState(true, true),
                2L, new VerificationStatusProvider.ListingBadgeState(true, false),
                3L, new VerificationStatusProvider.ListingBadgeState(false, true)
        ));

        List<ListingSummaryDto> enriched = enricher.enrich(items);

        verify(statusProvider, times(1)).getListingBadgeStates(List.of(1L, 2L, 3L));
        assertEquals(3, enriched.size());
        assertTrue(enriched.get(0).verified());
        assertTrue(enriched.get(0).verification().propertyVerified());
        assertFalse(enriched.get(1).verified());
        assertNull(enriched.get(1).verification());
        assertFalse(enriched.get(2).verified());
    }

    private static ListingSummaryDto summary(Long id) {
        return new ListingSummaryDto(
                id, "Titlu " + id, BigDecimal.valueOf(500), Currency.EUR, ListingStatus.ACTIVE,
                null, Instant.now(), PropertyType.APARTMENT, (short) 2, (short) 1,
                BigDecimal.valueOf(55), "București", LocalDate.of(2026, 12, 15),
                false, null, null, null, null
        );
    }
}
