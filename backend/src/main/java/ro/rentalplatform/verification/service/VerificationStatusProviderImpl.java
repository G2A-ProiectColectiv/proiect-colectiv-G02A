package ro.rentalplatform.verification.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.listing.dto.ListingVerificationView;
import ro.rentalplatform.listing.service.ListingVerificationService;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;
import ro.rentalplatform.verification.domain.VerificationRequest;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.repository.VerificationRequestRepository;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class VerificationStatusProviderImpl implements VerificationStatusProvider {

    private final UserService userService;
    private final ListingVerificationService listingVerificationService;
    private final VerificationRequestRepository requestRepository;

    public VerificationStatusProviderImpl(UserService userService,
                                          ListingVerificationService listingVerificationService,
                                          VerificationRequestRepository requestRepository) {
        this.userService = userService;
        this.listingVerificationService = listingVerificationService;
        this.requestRepository = requestRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isIdentityVerified(Long userId) {
        if (userId == null) {
            return false;
        }
        return userService.getById(userId).identityVerified();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Boolean> areIdentitiesVerified(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        return userService.findByIds(userIds).stream()
                .collect(Collectors.toMap(UserDto::id, UserDto::identityVerified));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, PropertyStatus> getPropertyStatuses(Collection<Long> listingIds) {
        if (listingIds == null || listingIds.isEmpty()) {
            return Map.of();
        }

        Map<Long, ListingVerificationView> listingsById = listingVerificationService.findVerificationViews(listingIds);
        Map<Long, VerificationRequest> latestRequests = new HashMap<>();
        for (VerificationRequest req : requestRepository.findByListingIdInOrderByCreatedAtDescIdDesc(listingIds)) {
            if (req.getListingId() != null) {
                latestRequests.putIfAbsent(req.getListingId(), req);
            }
        }

        Map<Long, PropertyStatus> result = new HashMap<>();
        for (Long listingId : listingIds) {
            ListingVerificationView view = listingsById.get(listingId);
            boolean propertyVerified = view != null && view.propertyVerifiedAt() != null;
            VerificationRequest req = latestRequests.get(listingId);

            VerificationStatus status;
            if (req != null) {
                status = req.getStatus();
            } else {
                status = propertyVerified ? VerificationStatus.APPROVED : VerificationStatus.NOT_SUBMITTED;
            }

            result.put(listingId, new PropertyStatus(
                    propertyVerified,
                    status,
                    req != null ? req.getRejectionReason() : null,
                    req != null ? req.getAdminComment() : null
            ));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, ListingBadgeState> getListingBadgeStates(Collection<Long> listingIds) {
        if (listingIds == null || listingIds.isEmpty()) {
            return Map.of();
        }
        return listingVerificationService.findVerificationViews(listingIds).entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> new ListingBadgeState(
                                entry.getValue().landlordIdentityVerified(),
                                entry.getValue().propertyVerifiedAt() != null
                        )
                ));
    }
}
