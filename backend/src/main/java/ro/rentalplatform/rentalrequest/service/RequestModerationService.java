package ro.rentalplatform.rentalrequest.service;

import org.springframework.data.domain.Pageable;
import ro.rentalplatform.common.domain.BlockReason;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.rentalrequest.dto.ModerationRequestDetails;
import ro.rentalplatform.rentalrequest.dto.ModerationRequestFilter;
import ro.rentalplatform.rentalrequest.dto.ModerationRequestSummary;

/** Serviciul de moderare a cererilor de închiriere folosit de panoul de administrare (PADM-15…PADM-17). */
public interface RequestModerationService {

    PageResponse<ModerationRequestSummary> search(ModerationRequestFilter filter, Pageable pageable);

    ModerationRequestDetails getById(Long id);

    void block(Long id, BlockReason reason, String comment, Long adminId);

    void unblock(Long id, Long adminId);

    void delete(Long id, BlockReason reason, Long adminId);
}
