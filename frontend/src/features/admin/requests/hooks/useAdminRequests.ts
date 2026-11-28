"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { getRequests } from "../api/adminRequestsApi";
import type { AdminRequestsParams } from "../types";
import { adminRequestKeys } from "./adminRequestKeys";

/** O pagina din lista de cereri; la schimbarea filtrelor o pastreaza pe cea veche pana vine urmatoarea. */
export function useAdminRequests(params: AdminRequestsParams) {
  return useQuery({
    queryKey: adminRequestKeys.list(params),
    queryFn: () => getRequests(params),
    placeholderData: keepPreviousData,
  });
}
