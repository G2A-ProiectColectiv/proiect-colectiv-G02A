"use client";

import {
  keepPreviousData,
  useQuery,
} from "@tanstack/react-query";

import { getReportGroups } from "../api/adminReportsApi";
import type { AdminReportGroupsParams } from "../types";

// Preia rapoartele grupate in functie de filtre si pagina.
export function useAdminReportGroups(
  params: AdminReportGroupsParams
) {
  return useQuery({
    queryKey: ["adminReports", "list", params],
    queryFn: () => getReportGroups(params),
    placeholderData: keepPreviousData,
  });
}
