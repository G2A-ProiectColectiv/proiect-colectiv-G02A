"use client";

import {
  useMutation,
  useQueryClient,
} from "@tanstack/react-query";

import { listingKeys } from "@/features/listings/hooks/listingKeys";
import { adminListingKeys } from "@/features/admin/listings/hooks/adminListingKeys";
import { MY_VERIFICATION_QUERY_KEY } from "@/features/verification/hooks/useMyVerification";

import { revokeVerification } from "../api/adminVerificationsApi";
import { adminVerificationKeys } from "./useAdminVerifications";

import type { RevokeVerificationRequest } from "../types";

// Retrage o verificare aprobata anterior.
export function useRevoke() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({
                   id,
                   request,
                 }: {
      id: number;
      request: RevokeVerificationRequest;
    }) => revokeVerification(id, request),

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
