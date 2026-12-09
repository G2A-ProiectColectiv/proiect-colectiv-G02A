package ro.rentalplatform.geo.provider.model;

/** Rezultatul matricei de distanțe pe jos pentru o destinație la indexul {@code destinationIndex}. */
public record MatrixEntry(
        int destinationIndex,
        Integer distanceMeters,
        Integer durationSeconds
) {

    public boolean isReachable() {
        return distanceMeters != null && durationSeconds != null;
    }
}
