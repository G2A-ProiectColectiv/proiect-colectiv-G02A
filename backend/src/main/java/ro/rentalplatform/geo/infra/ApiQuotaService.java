package ro.rentalplatform.geo.infra;

/** Gestionează cota de cereri pe minut și pe zi către furnizorii externi (GEOD-03). */
public interface ApiQuotaService {

    boolean tryAcquire(GeoProvider provider);

    default void acquireOrThrow(GeoProvider provider) {
        if (!tryAcquire(provider)) {
            throw new ProviderUnavailableException(
                    provider.key(),
                    "Cota pentru furnizorul " + provider.key() + " a fost atinsă."
            );
        }
    }

    int getDailyCount(GeoProvider provider);
}
