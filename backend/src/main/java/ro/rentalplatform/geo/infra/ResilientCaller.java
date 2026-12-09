package ro.rentalplatform.geo.infra;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Execută apeluri către furnizori externi cu reîncercări limitate și pauză exponențială (GEOD-03, NF-21).
 */
@Component
public class ResilientCaller {

    private final Sleeper sleeper;

    @Autowired
    public ResilientCaller() {
        this(duration -> Thread.sleep(duration.toMillis()));
    }

    public ResilientCaller(Sleeper sleeper) {
        this.sleeper = sleeper;
    }

    public <T> T execute(String provider, int maxRetries, Duration initialBackoff, Supplier<T> action) {
        int retries = Math.max(0, maxRetries);
        Duration baseBackoff = initialBackoff != null && !initialBackoff.isNegative()
                ? initialBackoff
                : Duration.ZERO;

        int totalAttempts = 1 + retries;
        RestClientException lastError = null;

        for (int attempt = 0; attempt < totalAttempts; attempt++) {
            try {
                return action.get();
            } catch (ProviderUnavailableException ex) {
                throw ex;
            } catch (RestClientException ex) {
                if (!isRetryable(ex)) {
                    throw new ProviderUnavailableException(
                            provider,
                            "Furnizorul " + provider + " a respins cererea: " + extractDetail(ex),
                            ex
                    );
                }
                lastError = ex;
                if (attempt + 1 < totalAttempts) {
                    sleepBackoff(provider, baseBackoff, attempt);
                }
            }
        }

        throw new ProviderUnavailableException(
                provider,
                "Furnizorul " + provider + " este indisponibil după " + totalAttempts
                        + " încercări (" + extractDetail(lastError) + ").",
                lastError
        );
    }

    private boolean isRetryable(RestClientException ex) {
        if (ex instanceof ResourceAccessException || ex instanceof HttpServerErrorException) {
            return true;
        }
        if (ex instanceof HttpClientErrorException.TooManyRequests) {
            return true;
        }
        return !(ex instanceof HttpClientErrorException);
    }

    private String extractDetail(RestClientException ex) {
        if (ex == null) {
            return "eroare necunoscută";
        }
        if (ex instanceof HttpStatusCodeException statusEx) {
            return "HTTP " + statusEx.getStatusCode().value();
        }
        if (ex.getCause() != null) {
            return ex.getCause().getClass().getSimpleName() + ": " + ex.getCause().getMessage();
        }
        return ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
    }

    private void sleepBackoff(String provider, Duration baseBackoff, int attempt) {
        if (baseBackoff.isZero()) {
            return;
        }
        long multiplier = 1L << Math.min(attempt, 10);
        Duration delay = baseBackoff.multipliedBy(multiplier);
        try {
            sleeper.sleep(delay);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ProviderUnavailableException(
                    provider,
                    "Așteptarea pentru reîncercarea furnizorului " + provider + " a fost întreruptă.",
                    ex
            );
        }
    }

    @FunctionalInterface
    public interface Sleeper {
        void sleep(Duration duration) throws InterruptedException;
    }
}
