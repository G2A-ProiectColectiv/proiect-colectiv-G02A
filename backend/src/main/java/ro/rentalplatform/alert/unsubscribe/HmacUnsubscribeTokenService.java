package ro.rentalplatform.alert.unsubscribe;

import org.springframework.stereotype.Component;
import ro.rentalplatform.alert.config.AlertProperties;
import ro.rentalplatform.common.exception.BadRequestException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

/**
 * Token semnat HMAC-SHA256: {@code base64url(căutare:utilizator:expirare).base64url(semnătură)}. Nu necesită
 * stare în baza de date și nu poate fi modificat fără secretul din {@code UNSUBSCRIBE_SECRET}.
 */
@Component
public class HmacUnsubscribeTokenService implements UnsubscribeTokenService {

    private static final String ALGORITHM = "HmacSHA256";
    private static final int MIN_SECRET_BYTES = 32;
    private static final String INVALID = "Linkul de dezabonare nu este valid sau a expirat.";

    private final SecretKeySpec key;
    private final Duration ttl;
    private final Clock clock;

    public HmacUnsubscribeTokenService(AlertProperties properties, Clock clock) {
        String secret = properties.getUnsubscribeSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "UNSUBSCRIBE_SECRET lipsește sau are mai puțin de " + MIN_SECRET_BYTES + " de caractere.");
        }
        this.key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM);
        this.ttl = Duration.ofDays(properties.getUnsubscribeTokenTtlDays());
        this.clock = clock;
    }

    @Override
    public String create(Long savedSearchId, Long userId) {
        long expiresAt = Instant.now(clock).plus(ttl).getEpochSecond();
        byte[] payload = (savedSearchId + ":" + userId + ":" + expiresAt).getBytes(StandardCharsets.UTF_8);
        return encode(payload) + "." + encode(sign(payload));
    }

    @Override
    public UnsubscribeClaims parse(String token) {
        if (token == null || token.isBlank()) {
            throw invalid();
        }
        String[] parts = token.split("\\.", -1);
        if (parts.length != 2) {
            throw invalid();
        }
        byte[] payload;
        byte[] signature;
        try {
            payload = Base64.getUrlDecoder().decode(parts[0]);
            signature = Base64.getUrlDecoder().decode(parts[1]);
        } catch (IllegalArgumentException ex) {
            throw invalid();
        }
        if (!MessageDigest.isEqual(sign(payload), signature)) {
            throw invalid();
        }
        return readClaims(payload);
    }

    private UnsubscribeClaims readClaims(byte[] payload) {
        String[] fields = new String(payload, StandardCharsets.UTF_8).split(":");
        if (fields.length != 3) {
            throw invalid();
        }
        try {
            long expiresAt = Long.parseLong(fields[2]);
            if (!Instant.now(clock).isBefore(Instant.ofEpochSecond(expiresAt))) {
                throw invalid();
            }
            return new UnsubscribeClaims(Long.parseLong(fields[0]), Long.parseLong(fields[1]));
        } catch (NumberFormatException ex) {
            throw invalid();
        }
    }

    private byte[] sign(byte[] payload) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(key);
            return mac.doFinal(payload);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("HMAC-SHA256 nu este disponibil.", ex);
        }
    }

    private static String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static BadRequestException invalid() {
        return new BadRequestException(INVALID);
    }
}
