"use client";

import {
  useMutation,
  useQueryClient,
} from "@tanstack/react-query";

import { verificationApi } from "../api/verificationApi";
import { MY_VERIFICATION_QUERY_KEY } from "./useMyVerification";

// Solicita stergerea documentelor unei verificari.
export function useDeleteDocuments() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: verificationApi.deleteDocuments,
    retry: false,

    onSuccess: () =>
      queryClient.invalidateQueries({
        queryKey: MY_VERIFICATION_QUERY_KEY,
      }),
  });
}
