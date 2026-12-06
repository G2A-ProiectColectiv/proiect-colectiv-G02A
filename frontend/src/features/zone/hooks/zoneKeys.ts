import type { TravelMode } from "../types";

export const zoneKeys = {
  all: ["zone"] as const,
  nearby: (listingId: number) => [...zoneKeys.all, "nearby", listingId] as const,
  route: (listingId: number, placeId: number, mode: TravelMode) =>
    [...zoneKeys.all, "route", listingId, placeId, mode] as const,
};
