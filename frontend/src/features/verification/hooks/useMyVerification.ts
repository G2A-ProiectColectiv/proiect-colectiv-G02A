"use client";

import { useQuery } from "@tanstack/react-query";
import { verificationApi } from "../api/verificationApi";

// Cheia utilizata pentru cache-ul verificarilor.
export const MY_VERIFICATION_QUERY_KEY = ["myVerification"] as const;

// Obtine situatia verificarilor proprietarului.
export function useMyVerification() {
  return useQuery({
    queryKey: MY_VERIFICATION_QUERY_KEY,
    queryFn: verificationApi.getMyVerification,
    retry: false,
  });
}
