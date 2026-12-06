"use client";

import { useQuery } from "@tanstack/react-query";
import { getNearbyPlaces } from "../api/zoneApi";
import { zoneKeys } from "./zoneKeys";

/** Cât de des întrebăm din nou cât timp calculul este în curs (ZONA-06). */
const COMPUTING_POLL_MS = 3_000;
/** Cât de des reîncercăm când serviciul de hărți nu a răspuns. */
const UNAVAILABLE_POLL_MS = 60_000;

/**
 * Secțiunea „În apropiere”. Cât timp statusul este `COMPUTING`, interogarea se repetă până vin
 * rezultatele; la `UNAVAILABLE` se reîncearcă rar, ca restul paginii să rămână neafectat.
 */
export function useNearbyPlaces(listingId: number) {
  return useQuery({
    queryKey: zoneKeys.nearby(listingId),
    queryFn: () => getNearbyPlaces(listingId),
    enabled: Number.isInteger(listingId) && listingId > 0,
    refetchInterval: (query) => {
      const status = query.state.data?.status;
      if (status === "COMPUTING") return COMPUTING_POLL_MS;
      if (status === "UNAVAILABLE") return UNAVAILABLE_POLL_MS;
      return false;
    },
  });
}
