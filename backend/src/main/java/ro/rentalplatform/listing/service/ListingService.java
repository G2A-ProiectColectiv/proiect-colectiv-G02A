package ro.rentalplatform.listing.service;

import org.springframework.data.domain.Pageable;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.dto.CreateListingDto;
import ro.rentalplatform.listing.dto.ListingDto;
import ro.rentalplatform.listing.dto.ListingReference;
import ro.rentalplatform.listing.dto.ListingSummaryDto;
import ro.rentalplatform.listing.dto.UpdateListingDto;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface ListingService {

    ListingDto create(CreateListingDto dto);

    ListingDto update(Long id, UpdateListingDto dto);

    ListingDto getOwned(Long id);

    PageResponse<ListingSummaryDto> listOwned(ListingStatus status, Pageable pageable);

    ListingDto changeStatus(Long id, ListingStatus newStatus);

    void delete(Long id);

    /** Vedere minimală a oricărui anunț (și a celor neactive), pentru alte module; inexistent → gol. */
    Optional<ListingReference> findReference(Long id);

    /** Vederi minimale în lot pentru alte module (fără N+1). */
    Map<Long, ListingReference> findReferences(Collection<Long> ids);
}
