package ro.rentalplatform.user.service;

public interface AccountService {
    void deleteOwnAccount(String rawPassword);

    void deleteByAdmin(Long userId, Long adminId);
}
