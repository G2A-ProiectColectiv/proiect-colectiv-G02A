CREATE TABLE nearby_places (
    id            BIGSERIAL PRIMARY KEY,
    listing_id    BIGINT NOT NULL,
    category      VARCHAR(50) NOT NULL,
    subtype_label VARCHAR(100) NOT NULL,
    name          VARCHAR(200) NOT NULL,
    osm_id        VARCHAR(64) NOT NULL,
    latitude      DOUBLE PRECISION NOT NULL,
    longitude     DOUBLE PRECISION NOT NULL,
    straight_m    INTEGER NOT NULL CHECK (straight_m >= 0),
    walk_m        INTEGER NOT NULL CHECK (walk_m >= 0),
    walk_s        INTEGER NOT NULL CHECK (walk_s >= 0),
    computed_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_nearby_places_listing
        FOREIGN KEY (listing_id) REFERENCES listings(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_nearby_places_listing_category ON nearby_places (listing_id, category);

ALTER TABLE listings ADD COLUMN zone_computed_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE listings ADD COLUMN zone_last_attempt_at TIMESTAMP WITH TIME ZONE;

CREATE INDEX idx_listings_zone_refresh ON listings (status, zone_computed_at);
