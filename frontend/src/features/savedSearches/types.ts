/* DTO-urile căutărilor salvate (vezi `api-endpoints-faza-B.md`, secțiunea 5). */

import type { Amenity, Currency, PropertyType } from "@/features/listings/types";

export type AlertFrequency = "INSTANT" | "DAILY" | "WEEKLY" | "OFF";

/** Exact filtrele din `GET /api/listings`. */
export interface SavedSearchFilters {
  minPrice?: number | null;
  maxPrice?: number | null;
  currency?: Currency | null;
  type?: PropertyType | null;
  minRooms?: number | null;
  minBathrooms?: number | null;
  minArea?: number | null;
  maxArea?: number | null;
  city?: string | null;
  amenities?: Amenity[] | null;
  availableBy?: string | null;
}

export interface SavedSearch {
  id: number;
  name: string;
  filters: SavedSearchFilters;
  sort: string | null;
  frequency: AlertFrequency;
  newMatches: number;
  lastSeenAt: string | null;
  createdAt: string;
}

export interface SavedSearchRequest {
  name: string;
  filters: SavedSearchFilters;
  sort?: string | null;
  frequency: AlertFrequency;
}

/** Limita din CAUT-12. */
export const MAX_SAVED_SEARCHES = 10;
