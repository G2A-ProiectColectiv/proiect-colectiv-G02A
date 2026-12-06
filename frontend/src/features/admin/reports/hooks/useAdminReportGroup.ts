"use client";

import { useQuery } from "@tanstack/react-query";

import { getReportGroup } from "../api/adminReportsApi";
import type { ReportTargetType } from "@/features/reports/types";

// Preia detaliile unui grup de rapoarte.
export function useAdminReportGroup(
  targetType: ReportTargetType,
  targetId: number
) {
  return useQuery({
    queryKey: [
      "adminReports",
      "detail",
      targetType,
      targetId,
    ],

    queryFn: () =>
      getReportGroup(targetType, targetId),

    enabled:
      Number.isInteger(targetId) && targetId > 0,
  });
}
