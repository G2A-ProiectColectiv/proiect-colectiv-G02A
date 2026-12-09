package ro.rentalplatform.verification.service;

import org.springframework.web.multipart.MultipartFile;
import ro.rentalplatform.verification.dto.MyVerificationDto;

public interface VerificationRequestService {

    void submitIdentity(MultipartFile idFront, MultipartFile idBack, boolean consent);

    void submitProperty(Long listingId, MultipartFile landRegistry);

    MyVerificationDto getMyVerification();

    void deleteOwnDocuments(Long verificationId);
}
