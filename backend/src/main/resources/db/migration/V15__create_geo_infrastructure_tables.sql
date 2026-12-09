CREATE TABLE external_api_usage (
    provider VARCHAR(50) NOT NULL,
    day      DATE NOT NULL,
    count    INTEGER NOT NULL DEFAULT 0 CHECK (count >= 0),
    PRIMARY KEY (provider, day)
);

CREATE TABLE geo_cell_cache (
    cell_key   VARCHAR(64) NOT NULL,
    category   VARCHAR(50) NOT NULL,
    payload    JSONB NOT NULL,
    fetched_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (cell_key, category)
);

CREATE INDEX idx_geo_cell_cache_fetched_at ON geo_cell_cache (fetched_at);
