import { AMENITY_LABELS } from "@/features/listings/constants/amenities";
import { PROPERTY_TYPE_LABELS } from "@/features/listings/constants/propertyTypes";
import {
  formatArea,
  formatBathrooms,
  formatDate,
  formatPrice,
  formatRooms,
} from "@/features/listings/utils/formatters";
import type { SavedSearchFilters } from "../types";

function range(min: string | null, max: string | null): string | null {
  if (min && max) return `${min} – ${max}`;
  if (min) return `de la ${min}`;
  return max ? `până la ${max}` : null;
}

/** Etichetele scurte ale filtrelor, pentru card și pentru dialogul de salvare. */
export function describeFilters(filters: SavedSearchFilters): string[] {
  const { currency, minPrice, maxPrice, minArea, maxArea } = filters;
  const price = (value: number | null | undefined) =>
    value != null && currency ? formatPrice(value, currency) : null;
  const area = (value: number | null | undefined) => (value != null ? formatArea(value) : null);

  return [
    filters.city,
    range(price(minPrice), price(maxPrice)) ?? (currency ? `Prețuri în ${currency}` : null),
    filters.type ? PROPERTY_TYPE_LABELS[filters.type] : null,
    filters.minRooms != null ? `minim ${formatRooms(filters.minRooms)}` : null,
    filters.minBathrooms != null ? `minim ${formatBathrooms(filters.minBathrooms)}` : null,
    range(area(minArea), area(maxArea)),
    filters.availableBy ? `disponibil până la ${formatDate(filters.availableBy)}` : null,
    ...(filters.amenities ?? []).map((amenity) => AMENITY_LABELS[amenity]),
  ].filter((item): item is string => Boolean(item));
}
