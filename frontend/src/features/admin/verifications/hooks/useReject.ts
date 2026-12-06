"use client";

import {
  useMutation,
  useQueryClient,
} from "@tanstack/react-query";

import { MY_VERIFICATION_QUERY_KEY } from "@/features/verification/hooks/useMyVerification";

import { rejectVerification } from "../api/adminVerificationsApi";
import { adminVerificationKeys } from "./useAdminVerifications";

import type { RejectVerificationRequest } from "../types";

// Respinge o verificare si actualizeaza statusul acesteia.
export function useReject() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({
                   id,
                   request,
                 }: {
      id: number;
      request: RejectVerificationRequest;
    }) => rejectVerification(id, request),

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
      ]),
  });
}
