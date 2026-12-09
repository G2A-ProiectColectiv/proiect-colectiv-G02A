package ro.rentalplatform.geo.provider;

import ro.rentalplatform.geo.provider.model.GeoPoint;
import ro.rentalplatform.geo.provider.model.MatrixEntry;
import ro.rentalplatform.geo.provider.model.RouteResult;

import java.util.List;

/** Contract pentru calculul matricei de distanțe pe jos și al traseelor (GEOD-01). */
public interface RoutingProvider {

    List<MatrixEntry> walkingMatrix(GeoPoint origin, List<GeoPoint> destinations);

    RouteResult route(GeoPoint origin, GeoPoint destination, String profile);
}
