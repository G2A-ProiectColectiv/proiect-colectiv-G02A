"use client";

import {
  useMutation,
  useQueryClient,
} from "@tanstack/react-query";

import { closeReports } from "../api/adminReportsApi";

import { adminListingKeys } from
    "@/features/admin/listings/hooks/adminListingKeys";

import { adminRequestKeys } from
    "@/features/admin/requests/hooks/adminRequestKeys";

import type { ReportTargetType } from "@/features/reports/types";
import type { CloseReportRequest } from "../types";

interface CloseReportsParams {
  targetType: ReportTargetType;
  targetId: number;
  request: CloseReportRequest;
}

// Gestioneaza inchiderea rapoartelor si actualizarea datelor.
export function useCloseReports() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({
                   targetType,
                   targetId,
                   request,
                 }: CloseReportsParams) =>
      closeReports(targetType, targetId, request),

    retry: false,

    onSuccess: () =>
      Promise.all([
        queryClient.invalidateQueries({
          queryKey: ["adminReports"],
        }),

        queryClient.invalidateQueries({
          queryKey: adminListingKeys.all,
        }),

        queryClient.invalidateQueries({
          queryKey: adminRequestKeys.all,
        }),
      ]),
  });
}
