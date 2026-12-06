"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";

import { getVerifications } from "../api/adminVerificationsApi";
import type { AdminVerificationsParams } from "../types";

// Cheile utilizate pentru cache-ul verificarilor administrative.
export const adminVerificationKeys = {
  all: ["adminVerifications"] as const,

  lists: () =>
    [...adminVerificationKeys.all, "list"] as const,

  list: (params: AdminVerificationsParams) =>
    [...adminVerificationKeys.lists(), params] as const,

  details: () =>
    [...adminVerificationKeys.all, "detail"] as const,

  detail: (id: number) =>
    [...adminVerificationKeys.details(), id] as const,
};

// Obtine lista paginata si filtrata a verificarilor.
export function useAdminVerifications(
  params: AdminVerificationsParams
) {
  return useQuery({
    queryKey: adminVerificationKeys.list(params),
    queryFn: () => getVerifications(params),
    placeholderData: keepPreviousData,
    retry: false,
    gcTime: 0,
  });
}
