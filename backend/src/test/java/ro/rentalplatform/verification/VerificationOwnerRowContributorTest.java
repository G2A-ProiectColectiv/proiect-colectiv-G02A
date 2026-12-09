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
import ro.rentalplatform.verification.domain.RejectionReason;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.service.VerificationOwnerRowContributor;
import ro.rentalplatform.verification.service.VerificationStatusProvider;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificationOwnerRowContributorTest {

    private static final Long OWNER_ID = 10L;

    @Mock
    private VerificationStatusProvider statusProvider;

    @InjectMocks
    private VerificationOwnerRowContributor contributor;

    @Test
    void whenIdentityNotVerifiedNextStepPromptsIdentityFirst() {
        when(statusProvider.isIdentityVerified(OWNER_ID)).thenReturn(false);
        when(statusProvider.getPropertyStatuses(List.of(1L))).thenReturn(Map.of(
                1L, new VerificationStatusProvider.PropertyStatus(
                        false, VerificationStatus.NOT_SUBMITTED, null, null
                )
        ));

        ListingSummaryDto row = contributor.contribute(OWNER_ID, List.of(summary(1L))).get(0);
        assertFalse(row.verified());
        assertFalse(row.verification().identityVerified());
        assertEquals("Verifică mai întâi identitatea.", row.verification().nextStep());
    }

    @Test
    void providesCorrectNextStepAndRevocationReasonForEachStatus() {
        when(statusProvider.isIdentityVerified(OWNER_ID)).thenReturn(true);
        when(statusProvider.getPropertyStatuses(List.of(1L, 2L, 3L, 4L, 5L))).thenReturn(Map.of(
                1L, new VerificationStatusProvider.PropertyStatus(false, VerificationStatus.NOT_SUBMITTED, null, null),
                2L, new VerificationStatusProvider.PropertyStatus(false, VerificationStatus.PENDING, null, null),
                3L, new VerificationStatusProvider.PropertyStatus(true, VerificationStatus.APPROVED, null, null),
                4L, new VerificationStatusProvider.PropertyStatus(
                        false, VerificationStatus.REJECTED, RejectionReason.ILLEGIBLE, "Poză neclară"
                ),
                5L, new VerificationStatusProvider.PropertyStatus(
                        false, VerificationStatus.REVOKED, null, "Locația modificată"
                )
        ));

        List<ListingSummaryDto> rows = contributor.contribute(
                OWNER_ID,
                List.of(summary(1L), summary(2L), summary(3L), summary(4L), summary(5L))
        );

        assertEquals(VerificationStatus.NOT_SUBMITTED, rows.get(0).verification().status());
        assertEquals("Încarcă extrasul de carte funciară.", rows.get(0).verification().nextStep());

        assertEquals(VerificationStatus.PENDING, rows.get(1).verification().status());
        assertEquals("Așteaptă decizia administratorului.", rows.get(1).verification().nextStep());

        assertTrue(rows.get(2).verified());
        assertEquals(VerificationStatus.APPROVED, rows.get(2).verification().status());

        assertEquals(VerificationStatus.REJECTED, rows.get(3).verification().status());
        assertTrue(rows.get(3).verification().revocationReason().contains("Poză neclară"));

        assertEquals(VerificationStatus.REVOKED, rows.get(4).verification().status());
        assertEquals("Locația modificată", rows.get(4).verification().revocationReason());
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
