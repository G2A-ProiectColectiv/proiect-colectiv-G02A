package ro.rentalplatform.alert;

import org.junit.jupiter.api.Test;
import ro.rentalplatform.alert.config.AlertProperties;
import ro.rentalplatform.alert.unsubscribe.HmacUnsubscribeTokenService;
import ro.rentalplatform.alert.unsubscribe.UnsubscribeTokenService.UnsubscribeClaims;
import ro.rentalplatform.common.exception.BadRequestException;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HmacUnsubscribeTokenServiceTest {

    private static final String SECRET = "unit-test-secret-with-at-least-32-bytes!!";
    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-05T10:00:00Z"));

    private HmacUnsubscribeTokenService service(String secret) {
        AlertProperties properties = new AlertProperties();
        properties.setUnsubscribeSecret(secret);
        return new HmacUnsubscribeTokenService(properties, clock);
    }

    @Test
    void validTokenReturnsTheSearchAndUser() {
        HmacUnsubscribeTokenService service = service(SECRET);

        UnsubscribeClaims claims = service.parse(service.create(42L, 7L));

        assertEquals(new UnsubscribeClaims(42L, 7L), claims);
    }

    @Test
    void modifiedTokenIsRefused() {
        HmacUnsubscribeTokenService service = service(SECRET);
        String token = service.create(42L, 7L);
        String[] parts = token.split("\\.");
        String forgedPayload = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("43:7:9999999999".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        assertThrows(BadRequestException.class, () -> service.parse(forgedPayload + "." + parts[1]));
        assertThrows(BadRequestException.class, () -> service.parse(parts[0] + "." + parts[1] + "x"));
        assertThrows(BadRequestException.class, () -> service.parse(token.substring(0, token.length() - 2)));
    }

    @Test
    void tokenSignedWithAnotherSecretIsRefused() {
        String token = service("another-secret-with-at-least-32-bytes!!!!").create(42L, 7L);

        assertThrows(BadRequestException.class, () -> service(SECRET).parse(token));
    }

    @Test
    void expiredTokenIsRefused() {
        HmacUnsubscribeTokenService service = service(SECRET);
        String token = service.create(42L, 7L);

        clock.set(Instant.parse("2026-12-05T10:00:00Z").plus(Duration.ofDays(366)));

        assertThrows(BadRequestException.class, () -> service.parse(token));
    }

    @Test
    void garbageIsRefused() {
        HmacUnsubscribeTokenService service = service(SECRET);

        for (String garbage : new String[] {null, "", "abc", "a.b.c", "!!!.???", "."}) {
            assertThrows(BadRequestException.class, () -> service.parse(garbage));
        }
    }

    @Test
    void missingOrShortSecretFailsAtStartup() {
        assertThrows(IllegalStateException.class, () -> service(null));
        assertThrows(IllegalStateException.class, () -> service("too-short"));
    }
}
