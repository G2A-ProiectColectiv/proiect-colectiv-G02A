import { buildQueryString } from "@/features/search/hooks/urlFilters";
import type { SavedSearch } from "../types";

/** Filtrele salvate → adresa paginii de căutare, pentru „Vezi rezultatele”. */
export function buildSearchUrl({ filters, sort }: Pick<SavedSearch, "filters" | "sort">): string {
  // `buildQueryString` sare peste valorile goale și unește dotările prin virgulă.
  const query = buildQueryString({ ...filters, sort });
  return query ? `/listings?${query}` : "/listings";
}
