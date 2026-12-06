import { httpClient } from "@/shared/api/httpClient";
import type { NearbyPlaces, RouteResult, TravelMode } from "../types";

/** Facilitățile din jurul unui anunț activ; serverul le citește din baza de date (ZONA-07). */
export async function getNearbyPlaces(listingId: number): Promise<NearbyPlaces> {
  const { data } = await httpClient.get<NearbyPlaces>(`/listings/${listingId}/nearby`);
  return data;
}

/** Traseul de la anunț la o facilitate; serverul îl păstrează în cache (TRASEU-04). */
export async function getRoute(
  listingId: number,
  placeId: number,
  mode: TravelMode,
): Promise<RouteResult> {
  const { data } = await httpClient.get<RouteResult>(`/listings/${listingId}/routes`, {
    params: { placeId, mode },
  });
  return data;
}
