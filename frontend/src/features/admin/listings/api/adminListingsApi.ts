import { httpClient } from "@/shared/api/httpClient";
import type { BlockContentRequest, DeleteContentRequest } from "@/shared/types/moderation";
import type { PageResponse } from "@/shared/types/api";
import type { AdminListingDetails, AdminListingsParams, AdminListingSummary } from "../types";

export async function getListings(
  params: AdminListingsParams,
): Promise<PageResponse<AdminListingSummary>> {
  const { data } = await httpClient.get<PageResponse<AdminListingSummary>>("/admin/listings", {
    params,
  });
  return data;
}

export async function getListing(id: number): Promise<AdminListingDetails> {
  const { data } = await httpClient.get<AdminListingDetails>(`/admin/listings/${id}`);
  return data;
}

export async function blockListing(id: number, request: BlockContentRequest): Promise<void> {
  await httpClient.post(`/admin/listings/${id}/block`, request);
}

export async function unblockListing(id: number): Promise<void> {
  await httpClient.post(`/admin/listings/${id}/unblock`);
}

/** Stergerea e logica (status DELETED); motivul trece in corpul cererii. */
export async function deleteListing(id: number, request: DeleteContentRequest): Promise<void> {
  await httpClient.delete(`/admin/listings/${id}`, { data: request });
}
