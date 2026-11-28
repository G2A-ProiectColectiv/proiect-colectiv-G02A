"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { getListings } from "../api/adminListingsApi";
import type { AdminListingsParams } from "../types";
import { adminListingKeys } from "./adminListingKeys";

/** O pagina din lista de anunturi; la schimbarea filtrelor o pastreaza pe cea veche pana vine urmatoarea. */
export function useAdminListings(params: AdminListingsParams) {
  return useQuery({
    queryKey: adminListingKeys.list(params),
    queryFn: () => getListings(params),
    placeholderData: keepPreviousData,
  });
}
