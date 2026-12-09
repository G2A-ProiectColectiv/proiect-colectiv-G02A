package ro.rentalplatform.route.domain;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/** Cheie primară compusă pentru {@link RouteCache}. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class RouteCacheId implements Serializable {

    private Long listingId;
    private Long placeId;
    private TravelMode mode;
}
