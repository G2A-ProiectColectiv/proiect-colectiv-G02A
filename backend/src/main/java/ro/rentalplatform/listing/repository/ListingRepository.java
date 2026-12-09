package ro.rentalplatform.listing.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.rentalplatform.listing.domain.Listing;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.user.domain.UserStatus;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long>, JpaSpecificationExecutor<Listing> {

    Page<Listing> findByLandlordIdAndStatusNot(Long landlordId, ListingStatus excludedStatus, Pageable pageable);

    Page<Listing> findByLandlordIdAndStatus(Long landlordId, ListingStatus status, Pageable pageable);

    Page<Listing> findByLandlordIdAndStatusIn(Long landlordId, Collection<ListingStatus> statuses, Pageable pageable);

    List<Listing> findByLandlordIdAndStatusNot(Long landlordId, ListingStatus excludedStatus);

    @Query("SELECT l.landlord.id, COUNT(l) FROM Listing l WHERE l.landlord.id IN :landlordIds GROUP BY l.landlord.id")
    List<Object[]> countGroupedByLandlordIds(@Param("landlordIds") Collection<Long> landlordIds);

    @Query("""
            SELECT l.id FROM Listing l
            WHERE l.status = :activeStatus
              AND l.landlord.status = :activeUserStatus
              AND (l.zoneComputedAt IS NULL OR l.zoneComputedAt < :staleBefore)
            ORDER BY CASE WHEN l.zoneComputedAt IS NULL THEN 0 ELSE 1 END, l.zoneComputedAt ASC, l.id ASC
            """)
    List<Long> findActiveIdsNeedingZoneRefresh(
            @Param("activeStatus") ListingStatus activeStatus,
            @Param("activeUserStatus") UserStatus activeUserStatus,
            @Param("staleBefore") Instant staleBefore
    );
}

