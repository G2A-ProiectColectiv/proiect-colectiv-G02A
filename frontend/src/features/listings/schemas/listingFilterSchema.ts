import { listingSearchSchema, type ListingSearchFilters } from "./listingSearchSchema";

/** Regula din CAUT-17: un preț fără monedă este invalid. */
export const listingFilterSchema = listingSearchSchema.refine(
  (filters) =>
    filters.currency !== undefined ||
    (filters.minPrice === undefined && filters.maxPrice === undefined),
  { path: ["currency"], message: "Alege moneda pentru a filtra după preț." },
);

/**
 * Pentru linkuri vechi sau scrise de mână: fără monedă, prețul și sortarea după preț
 * se ignoră, în loc să primim `400` de la server (CAUT-17, CAUT-18).
 */
export function withoutPriceUnlessCurrency(filters: ListingSearchFilters): ListingSearchFilters {
  if (filters.currency) return filters;

  const { minPrice, maxPrice, sort, ...rest } = filters;
  void minPrice;
  void maxPrice;
  return { ...rest, sort: sort?.startsWith("price") ? undefined : sort };
}
