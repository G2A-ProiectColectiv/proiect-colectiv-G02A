
"use client";

import { useQuery } from "@tanstack/react-query";

import { getVerification } from "../api/adminVerificationsApi";
import { adminVerificationKeys } from "./useAdminVerifications";

// Obtine detaliile unei cereri de verificare.
export function useAdminVerification(id: number) {
  return useQuery({
    queryKey: adminVerificationKeys.detail(id),
    queryFn: () => getVerification(id),
    enabled: Number.isInteger(id) && id > 0,
    retry: false,
    gcTime: 0,
  });
}
