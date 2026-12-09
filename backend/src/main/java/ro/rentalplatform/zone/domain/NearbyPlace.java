package ro.rentalplatform.zone.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ro.rentalplatform.geo.provider.model.PlaceCategory;

import java.time.Instant;

/** Facilitate calculată și salvată pentru un anunț în tabela {@code nearby_places} (ZONA-02, NF-28). */
@Entity
@Table(name = "nearby_places")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NearbyPlace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private PlaceCategory category;

    @Column(name = "subtype_label", nullable = false, length = 100)
    private String subtypeLabel;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "osm_id", nullable = false, length = 64)
    private String osmId;

    @Column(name = "latitude", nullable = false)
    private double latitude;

    @Column(name = "longitude", nullable = false)
    private double longitude;

    @Column(name = "straight_m", nullable = false)
    private int straightM;

    @Column(name = "walk_m", nullable = false)
    private int walkM;

    @Column(name = "walk_s", nullable = false)
    private int walkS;

    @Column(name = "computed_at", nullable = false)
    private Instant computedAt;
}
