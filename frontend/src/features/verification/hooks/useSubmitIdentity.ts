"use client";

import {
  useMutation,
  useQueryClient,
} from "@tanstack/react-query";

import { verificationApi } from "../api/verificationApi";
import { MY_VERIFICATION_QUERY_KEY } from "./useMyVerification";

// Trimite documentele necesare verificarii identitatii.
export function useSubmitIdentity() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: verificationApi.submitIdentity,
    retry: false,
    gcTime: 0,

    onSuccess: () =>
      queryClient.invalidateQueries({
        queryKey: MY_VERIFICATION_QUERY_KEY,
      }),
  });
}
