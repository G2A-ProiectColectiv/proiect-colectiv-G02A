import { httpClient } from "@/shared/api/httpClient";
import type { PageResponse } from "@/shared/types/api";

import type {
  AdminVerificationSummary,
  AdminVerificationDetails,
  AdminVerificationsParams,
  ApproveVerificationRequest,
  RejectVerificationRequest,
  RevokeVerificationRequest,
} from "../types";

// Obtine lista paginata a cererilor de verificare.
export async function getVerifications(
  params: AdminVerificationsParams,
): Promise<PageResponse<AdminVerificationSummary>> {
  const { data } = await httpClient.get<
    PageResponse<AdminVerificationSummary>
  >("/admin/verifications", {
    params,
  });

  return data;
}

// Obtine detaliile unei cereri de verificare.
export async function getVerification(
  id: number,
): Promise<AdminVerificationDetails> {
  const { data } =
    await httpClient.get<AdminVerificationDetails>(
      `/admin/verifications/${id}`,
    );

  return data;
}

// Obtine documentul prin endpoint-ul securizat.
export async function getVerificationDocument(
  verificationId: number,
  documentId: number,
  signal?: AbortSignal,
): Promise<Blob> {
  const { data } = await httpClient.get<Blob>(
    `/admin/verifications/${verificationId}/documents/${documentId}`,
    {
      responseType: "blob",
      signal,
    },
  );

  return data;
}

// Aproba o cerere de verificare.
export async function approveVerification(
  id: number,
  request: ApproveVerificationRequest,
): Promise<void> {
  await httpClient.post(
    `/admin/verifications/${id}/approve`,
    request,
  );
}

// Respinge o cerere de verificare.
export async function rejectVerification(
  id: number,
  request: RejectVerificationRequest,
): Promise<void> {
  await httpClient.post(
    `/admin/verifications/${id}/reject`,
    request,
  );
}

// Retrage o verificare aprobata anterior.
export async function revokeVerification(
  id: number,
  request: RevokeVerificationRequest,
): Promise<void> {
  await httpClient.post(
    `/admin/verifications/${id}/revoke`,
    request,
  );
}
