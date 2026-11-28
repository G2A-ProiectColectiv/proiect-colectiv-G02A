"use client";

import { useQuery } from "@tanstack/react-query";
import { getRequest } from "../api/adminRequestsApi";
import { adminRequestKeys } from "./adminRequestKeys";

/** O cerere cu datele interne, pentru pagina de detalii a adminului. */
export function useAdminRequest(id: number) {
  return useQuery({
    queryKey: adminRequestKeys.detail(id),
    queryFn: () => getRequest(id),
    enabled: Number.isInteger(id) && id > 0,
    // Un 404 nu se rezolva singur.
    retry: false,
  });
}
