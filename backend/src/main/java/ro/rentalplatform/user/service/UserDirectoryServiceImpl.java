package ro.rentalplatform.user.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.ForbiddenOperationException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.user.domain.Role;
import ro.rentalplatform.user.domain.User;
import ro.rentalplatform.user.domain.UserStatus;
import ro.rentalplatform.user.dto.UserAdminView;
import ro.rentalplatform.user.repository.UserRepository;
import ro.rentalplatform.user.repository.UserSpecifications;

import java.util.Locale;

@Service
public class UserDirectoryServiceImpl implements UserDirectoryService {

    private final UserRepository userRepository;

    public UserDirectoryServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserAdminView> searchUsers(String search, Role role, Pageable pageable) {
        Page<UserAdminView> page = userRepository
                .findAll(UserSpecifications.fromAdminCriteria(search, role), pageable)
                .map(UserDirectoryServiceImpl::toView);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public UserAdminView getUserForAdmin(Long id) {
        return toView(findEditableUser(id));
    }

    @Override
    @Transactional
    public UserAdminView updateUserByAdmin(Long id,
                                            String firstName,
                                            String lastName,
                                            String email,
                                            String phone,
                                            String bio) {
        User user = findEditableUser(id);
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailAndIdNot(normalizedEmail, id)) {
            throw new ConflictException("Adresa de email este deja folosită.");
        }

        user.setFirstName(firstName.trim());
        user.setLastName(lastName.trim());
        user.setEmail(normalizedEmail);
        user.setPhone(blankToNull(phone));
        user.setBio(blankToNull(bio));

        return toView(userRepository.save(user));
    }

    private User findEditableUser(Long id) {
        User user = userRepository.findById(id)
                .filter(candidate -> candidate.getStatus() != UserStatus.DELETED)
                .orElseThrow(() -> new NotFoundException("Utilizatorul nu a fost găsit."));
        if (user.getRole() == Role.ADMIN) {
            throw new ForbiddenOperationException("Conturile de administrator nu pot fi modificate.");
        }
        return user;
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static UserAdminView toView(User user) {
        return new UserAdminView(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.getBio(),
                user.getRole(),
                user.getStatus(),
                user.getAvatarUrl(),
                user.getCreatedAt()
        );
    }
}
