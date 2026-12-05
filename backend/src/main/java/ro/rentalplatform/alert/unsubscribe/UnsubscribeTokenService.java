package ro.rentalplatform.alert.unsubscribe;

public interface UnsubscribeTokenService {

    String create(Long savedSearchId, Long userId);

    /** Un token modificat, expirat sau în alt format dă 400. */
    UnsubscribeClaims parse(String token);

    record UnsubscribeClaims(Long savedSearchId, Long userId) {
    }
}
