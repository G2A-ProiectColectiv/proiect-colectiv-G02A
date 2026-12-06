"use client";

import {
  useMutation,
  useQueryClient,
} from "@tanstack/react-query";

import { listingKeys } from "@/features/listings/hooks/listingKeys";
import { adminListingKeys } from "@/features/admin/listings/hooks/adminListingKeys";
import { MY_VERIFICATION_QUERY_KEY } from "@/features/verification/hooks/useMyVerification";

import { approveVerification } from "../api/adminVerificationsApi";
import { adminVerificationKeys } from "./useAdminVerifications";

import type { ApproveVerificationRequest } from "../types";

// Aproba o verificare si actualizeaza datele din cache.
export function useApprove() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({
                   id,
                   request,
                 }: {
      id: number;
      request: ApproveVerificationRequest;
    }) => approveVerification(id, request),

    retry: false,
    gcTime: 0,

    onSuccess: () =>
      Promise.all([
        queryClient.invalidateQueries({
          queryKey: adminVerificationKeys.all,
        }),

        queryClient.invalidateQueries({
          queryKey: MY_VERIFICATION_QUERY_KEY,
        }),

        queryClient.invalidateQueries({
          queryKey: listingKeys.all,
        }),

        queryClient.invalidateQueries({
          queryKey: adminListingKeys.all,
        }),
      ]),
  });
}
