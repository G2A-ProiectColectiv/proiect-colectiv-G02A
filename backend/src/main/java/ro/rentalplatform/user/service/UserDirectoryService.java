package ro.rentalplatform.user.service;

import org.springframework.data.domain.Pageable;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.user.domain.Role;
import ro.rentalplatform.user.dto.UserAdminView;

/** Interfață internă prin care {@code admin} citește și actualizează utilizatorii fără acces direct la repository. */
public interface UserDirectoryService {

    PageResponse<UserAdminView> searchUsers(String search, Role role, Pageable pageable);

    UserAdminView getUserForAdmin(Long id);

    UserAdminView updateUserByAdmin(Long id, String firstName, String lastName, String email, String phone, String bio);
}
