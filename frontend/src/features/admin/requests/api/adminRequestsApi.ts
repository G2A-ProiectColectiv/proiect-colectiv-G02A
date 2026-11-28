import { httpClient } from "@/shared/api/httpClient";
import type { PageResponse } from "@/shared/types/api";
import type { BlockContentRequest, DeleteContentRequest } from "@/shared/types/moderation";
import type { AdminRequestDetails, AdminRequestsParams, AdminRequestSummary } from "../types";

export async function getRequests(
  params: AdminRequestsParams,
): Promise<PageResponse<AdminRequestSummary>> {
  const { data } = await httpClient.get<PageResponse<AdminRequestSummary>>("/admin/requests", {
    params,
  });
  return data;
}

export async function getRequest(id: number): Promise<AdminRequestDetails> {
  const { data } = await httpClient.get<AdminRequestDetails>(`/admin/requests/${id}`);
  return data;
}

export async function blockRequest(id: number, request: BlockContentRequest): Promise<void> {
  await httpClient.post(`/admin/requests/${id}/block`, request);
}

export async function unblockRequest(id: number): Promise<void> {
  await httpClient.post(`/admin/requests/${id}/unblock`);
}

/** Stergerea e logica (status DELETED); motivul trece in corpul cererii. */
export async function deleteRequest(id: number, request: DeleteContentRequest): Promise<void> {
  await httpClient.delete(`/admin/requests/${id}`, { data: request });
}
