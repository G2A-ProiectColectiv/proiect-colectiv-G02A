import { httpClient } from "@/shared/api/httpClient";
import type { AlertFrequency, SavedSearch, SavedSearchRequest } from "../types";

export async function getSavedSearches(): Promise<SavedSearch[]> {
  const { data } = await httpClient.get<SavedSearch[]>("/saved-searches");
  return data;
}

export async function createSavedSearch(request: SavedSearchRequest): Promise<SavedSearch> {
  const { data } = await httpClient.post<SavedSearch>("/saved-searches", request);
  return data;
}

export async function updateSavedSearch(
  id: number,
  request: SavedSearchRequest,
): Promise<SavedSearch> {
  const { data } = await httpClient.put<SavedSearch>(`/saved-searches/${id}`, request);
  return data;
}

export async function changeAlertFrequency(
  id: number,
  frequency: AlertFrequency,
): Promise<SavedSearch> {
  const url = `/saved-searches/${id}/alerts`;
  const { data } = await httpClient.patch<SavedSearch>(url, { frequency });
  return data;
}

export async function markSearchSeen(id: number): Promise<void> {
  await httpClient.post(`/saved-searches/${id}/seen`);
}

export async function deleteSavedSearch(id: number): Promise<void> {
  await httpClient.delete(`/saved-searches/${id}`);
}
