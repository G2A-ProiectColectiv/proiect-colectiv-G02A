"use client";

import { useQuery } from "@tanstack/react-query";
import { getRoute } from "../api/zoneApi";
import type { TravelMode } from "../types";
import { zoneKeys } from "./zoneKeys";

/**
 * Traseul până la facilitatea aleasă. Nu pornește până nu se alege un loc (click în listă sau
 * pe hartă). Același traseu nu se mai cere a doua oară în sesiune.
 */
export function useRoute(listingId: number, placeId: number | null, mode: TravelMode) {
  return useQuery({
    queryKey: zoneKeys.route(listingId, placeId ?? 0, mode),
    queryFn: () => getRoute(listingId, placeId as number, mode),
    enabled: placeId !== null,
    staleTime: Infinity,
    retry: false,
  });
}
