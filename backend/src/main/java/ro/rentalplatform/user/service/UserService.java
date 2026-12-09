package ro.rentalplatform.user.service;

import org.springframework.web.multipart.MultipartFile;
import ro.rentalplatform.user.dto.UpdateProfileRequest;
import ro.rentalplatform.user.dto.UserDto;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface UserService {
    UserDto getCurrentUser();
    UserDto updateProfile(UpdateProfileRequest request);
    UserDto updateAvatar(MultipartFile file);
    void removeAvatar();

    /** Utilizatorul cu id-ul dat (orice status); inexistent → 404. */
    UserDto getById(Long id);

    /** Utilizatorii cu id-urile date, într-o singură interogare; id-urile inexistente sunt omise. */
    List<UserDto> findByIds(Collection<Long> ids);

    void markIdentityVerified(Long userId, Instant verifiedAt, String verifiedName);

    void clearIdentityVerification(Long userId);
}
