package ro.rentalplatform.listing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import ro.rentalplatform.AbstractIntegrationTest;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.listing.domain.Listing;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.domain.PropertyType;
import ro.rentalplatform.listing.dto.ListingSearchCriteria;
import ro.rentalplatform.listing.dto.ListingSummaryDto;
import ro.rentalplatform.listing.repository.ListingRepository;
import ro.rentalplatform.listing.service.ListingSearchService;
import ro.rentalplatform.report.domain.Report;
import ro.rentalplatform.report.domain.ReportReason;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.repository.ReportGroupProjection;
import ro.rentalplatform.report.repository.ReportRepository;
import ro.rentalplatform.user.domain.Role;
import ro.rentalplatform.user.domain.User;
import ro.rentalplatform.user.domain.UserStatus;
import ro.rentalplatform.user.repository.UserRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListingSpecificationsVerifiedTest extends AbstractIntegrationTest {

    @Autowired
    private ListingSearchService searchService;
    @Autowired
    private ListingRepository listingRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ReportRepository reportRepository;

    private Listing bothVerified;
    private Listing onlyPropertyVerified;
    private Listing onlyIdentityVerified;

    @BeforeEach
    void setUpData() {
        Instant now = Instant.now();

        User verifiedLandlord = userRepository.save(User.builder()
                .email("verified@test.ro")
                .passwordHash("hash")
                .firstName("Ion")
                .lastName("Verificat")
                .role(Role.LANDLORD)
                .status(UserStatus.ACTIVE)
                .identityVerifiedAt(now)
                .identityVerifiedName("Ion Verificat")
                .build());

        User unverifiedLandlord = userRepository.save(User.builder()
                .email("unverified@test.ro")
                .passwordHash("hash")
                .firstName("Vasile")
                .lastName("Neverificat")
                .role(Role.LANDLORD)
                .status(UserStatus.ACTIVE)
                .build());

        bothVerified = listingRepository.save(buildListing(verifiedLandlord, "Verificat complet", now, "CAD-1"));
        onlyIdentityVerified = listingRepository.save(buildListing(verifiedLandlord, "Doar identitate", null, null));
        onlyPropertyVerified = listingRepository.save(buildListing(unverifiedLandlord, "Doar proprietate", now, "CAD-2"));
    }

    @Test
    void verifiedOnlyFilterReturnsOnlyListingsWithBothIdentityAndPropertyVerified() {
        ListingSearchCriteria criteria = new ListingSearchCriteria(
                null, null, null, null, null, null, null, null, null, null, null, true, null
        );

        PageResponse<ListingSummaryDto> page = searchService.search(criteria, PageRequest.of(0, 20));

        assertEquals(1, page.items().size());
        assertEquals(bothVerified.getId(), page.items().get(0).id());
        assertTrue(page.items().get(0).verified());
    }

    @Test
    void sortingByVerifiedDescPlacesFullyVerifiedListingsFirst() {
        ListingSearchCriteria criteria = new ListingSearchCriteria(
                null, null, null, null, null, null, null, null, null, null, null, null, null
        );

        PageResponse<ListingSummaryDto> page = searchService.search(
                criteria, PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "verified"))
        );

        assertEquals(3, page.items().size());
        assertEquals(bothVerified.getId(), page.items().get(0).id());
        assertTrue(page.items().get(0).verified());
        assertFalse(page.items().get(1).verified());
        assertFalse(page.items().get(2).verified());
        assertEquals(List.of(onlyPropertyVerified.getId(), onlyIdentityVerified.getId()).size(), 2);
    }

    @Test
    void groupedReportsNativeQueryWorksAgainstPostgres() {
        User tenant = userRepository.save(User.builder()
                .email("tenant@test.ro")
                .passwordHash("hash")
                .firstName("Ana")
                .lastName("Pop")
                .role(Role.TENANT)
                .status(UserStatus.ACTIVE)
                .build());

        reportRepository.save(Report.builder()
                .reporterId(tenant.getId())
                .targetType(ReportTargetType.LISTING)
                .targetId(bothVerified.getId())
                .reason(ReportReason.FAKE_OR_MISLEADING)
                .status(ReportStatus.NEW)
                .createdAt(Instant.now())
                .build());

        var groups = reportRepository.findGroupedReports(null, "NEW", null, PageRequest.of(0, 10));
        assertEquals(1, groups.getTotalElements());
        ReportGroupProjection row = groups.getContent().get(0);
        assertEquals(ReportTargetType.LISTING, row.getTargetType());
        assertEquals(bothVerified.getId(), row.getTargetId());
        assertEquals(1L, row.getOpenCount());
        assertEquals(ReportReason.FAKE_OR_MISLEADING, row.getTopReason());
        assertEquals(ReportStatus.NEW, row.getStatus());
    }

    private static Listing buildListing(User landlord, String title, Instant propertyVerifiedAt, String cadastral) {
        return Listing.builder()
                .landlord(landlord)
                .title(title)
                .description("Descriere completă")
                .type(PropertyType.APARTMENT)
                .price(BigDecimal.valueOf(500))
                .currency(Currency.EUR)
                .rooms((short) 2)
                .bathrooms((short) 1)
                .areaSqm(BigDecimal.valueOf(55))
                .address("Str. Exemplu 1")
                .city("București")
                .latitude(44.43)
                .longitude(26.10)
                .googleMapsUrl("https://maps.google.com/?q=44.43,26.10")
                .availableFrom(LocalDate.of(2026, 12, 20))
                .status(ListingStatus.ACTIVE)
                .propertyVerifiedAt(propertyVerifiedAt)
                .cadastralNumber(cadastral)
                .build();
    }
}
