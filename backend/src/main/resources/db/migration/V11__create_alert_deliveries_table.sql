CREATE TABLE alert_deliveries (
    saved_search_id BIGINT NOT NULL,
    listing_id      BIGINT NOT NULL,
    reason          VARCHAR(20) NOT NULL CHECK (reason IN ('NEW', 'REACTIVATED')),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- nul = în așteptare (potrivire înregistrată, email netrimis încă); folosit la gruparea din fereastra „imediat”
    sent_at         TIMESTAMP WITH TIME ZONE,

    -- Același anunț nu intră a doua oară pentru aceeași căutare (ALERT-05)
    PRIMARY KEY (saved_search_id, listing_id),

    CONSTRAINT fk_alert_deliveries_saved_search
        FOREIGN KEY (saved_search_id) REFERENCES saved_searches(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_alert_deliveries_listing
        FOREIGN KEY (listing_id) REFERENCES listings(id)
        ON DELETE CASCADE
);

-- Interogările de trimitere citesc doar rândurile în așteptare
CREATE INDEX idx_alert_deliveries_pending ON alert_deliveries (saved_search_id, created_at)
    WHERE sent_at IS NULL;
