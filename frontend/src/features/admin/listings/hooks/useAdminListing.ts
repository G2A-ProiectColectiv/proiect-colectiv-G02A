"use client";

import { useQuery } from "@tanstack/react-query";
import { getListing } from "../api/adminListingsApi";
import { adminListingKeys } from "./adminListingKeys";

/** Un anunt cu datele interne, pentru pagina de detalii a adminului. */
export function useAdminListing(id: number) {
  return useQuery({
    queryKey: adminListingKeys.detail(id),
    queryFn: () => getListing(id),
    enabled: Number.isInteger(id) && id > 0,
    // Un 404 nu se rezolva singur.
    retry: false,
  });
}
