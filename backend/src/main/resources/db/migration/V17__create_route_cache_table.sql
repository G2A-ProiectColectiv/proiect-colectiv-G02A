CREATE TABLE route_cache (
    listing_id  BIGINT NOT NULL,
    place_id    BIGINT NOT NULL,
    mode        VARCHAR(20) NOT NULL CHECK (mode IN ('FOOT', 'BICYCLE', 'CAR')),
    geometry    TEXT NOT NULL,
    distance_m  INTEGER NOT NULL CHECK (distance_m >= 0),
    duration_s  INTEGER NOT NULL CHECK (duration_s >= 0),
    computed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (listing_id, place_id, mode),
    CONSTRAINT fk_route_cache_listing
        FOREIGN KEY (listing_id) REFERENCES listings(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_route_cache_place
        FOREIGN KEY (place_id) REFERENCES nearby_places(id)
        ON DELETE CASCADE
);
