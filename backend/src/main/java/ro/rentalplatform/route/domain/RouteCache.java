package ro.rentalplatform.route.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** Traseu păstrat în cache pentru perechea (anunț, facilitate, mod de deplasare) (TRASEU-04). */
@Entity
@Table(name = "route_cache")
@IdClass(RouteCacheId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteCache {

    @Id
    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    @Id
    @Column(name = "place_id", nullable = false)
    private Long placeId;

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "mode", nullable = false, length = 20)
    private TravelMode mode;

    @Column(name = "geometry", nullable = false, columnDefinition = "TEXT")
    private String geometry;

    @Column(name = "distance_m", nullable = false)
    private int distanceM;

    @Column(name = "duration_s", nullable = false)
    private int durationS;

    @Column(name = "computed_at", nullable = false)
    private Instant computedAt;
}
