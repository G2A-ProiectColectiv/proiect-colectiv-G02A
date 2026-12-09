package ro.rentalplatform.geo.provider.model;

/** Candidat de facilitate returnat de furnizorul de locuri și păstrat în cache-ul de celulă. */
public record PlaceCandidate(
        String osmId,
        PlaceCategory category,
        String subtypeLabel,
        String name,
        double latitude,
        double longitude
) {
}
