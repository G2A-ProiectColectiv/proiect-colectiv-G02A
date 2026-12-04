package ro.rentalplatform.security;

import java.time.Instant;

public interface JwtService {
    String generateToken(UserPrincipal userPrincipal);

    UserPrincipal parseToken(String token);

    /** Momentul expirării unui token valid; un token invalid sau expirat aruncă excepție. */
    Instant getExpiration(String token);
}
