package ro.rentalplatform.listing.service;

import org.springframework.data.domain.Pageable;
import ro.rentalplatform.common.domain.BlockReason;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.listing.dto.ModerationListingDetails;
import ro.rentalplatform.listing.dto.ModerationListingFilter;
import ro.rentalplatform.listing.dto.ModerationListingSummary;

/** Serviciul de moderare a anunțurilor folosit de panoul de administrare (PADM-05…PADM-14). */
public interface ListingModerationService {

    PageResponse<ModerationListingSummary> search(ModerationListingFilter filter, Pageable pageable);

    ModerationListingDetails getById(Long id);

    void block(Long id, BlockReason reason, String comment, Long adminId);

    void unblock(Long id, Long adminId);

    void delete(Long id, BlockReason reason, Long adminId);
}
