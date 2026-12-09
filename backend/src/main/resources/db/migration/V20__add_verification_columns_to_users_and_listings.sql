-- Coloanele de verificare pe utilizatori și anunțuri + unicitate număr cadastral aprobat (VER-08, BADGE-03)
ALTER TABLE users
    ADD COLUMN identity_verified_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN identity_verified_name VARCHAR(255);

ALTER TABLE listings
    ADD COLUMN property_verified_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN cadastral_number VARCHAR(100);

CREATE UNIQUE INDEX uk_listings_approved_cadastral
    ON listings (LOWER(TRIM(cadastral_number)))
    WHERE property_verified_at IS NOT NULL AND cadastral_number IS NOT NULL;

CREATE INDEX idx_listings_property_verified
    ON listings (property_verified_at)
    WHERE property_verified_at IS NOT NULL;
