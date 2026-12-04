-- Filtrul după monedă (etapa 2.9): prețul și bugetul se compară doar în aceeași monedă

CREATE INDEX IF NOT EXISTS idx_listings_currency_price ON listings(currency, price);
CREATE INDEX IF NOT EXISTS idx_rental_requests_currency_budget_max ON rental_requests(currency, budget_max);
