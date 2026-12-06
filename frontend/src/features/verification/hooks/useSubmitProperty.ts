"use client";

import {
  useMutation,
  useQueryClient,
} from "@tanstack/react-query";

import { verificationApi } from "../api/verificationApi";
import { MY_VERIFICATION_QUERY_KEY } from "./useMyVerification";

// Trimite documentul necesar verificarii proprietatii.
export function useSubmitProperty() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: verificationApi.submitProperty,
    retry: false,
    gcTime: 0,

    onSuccess: () =>
      queryClient.invalidateQueries({
        queryKey: MY_VERIFICATION_QUERY_KEY,
      }),
  });
}
