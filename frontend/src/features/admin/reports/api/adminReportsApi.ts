import { httpClient } from "@/shared/api/httpClient";

import type { PageResponse } from "@/shared/types/api";
import type { ReportTargetType } from "@/features/reports/types";

import type {
  AdminReportGroup,
  AdminReportGroupDetails,
  AdminReportGroupsParams,
  CloseReportRequest,
} from "../types";

// Preia lista paginata a rapoartelor grupate.
export async function getReportGroups(
  params: AdminReportGroupsParams
): Promise<PageResponse<AdminReportGroup>> {
  const { data } = await httpClient.get<
    PageResponse<AdminReportGroup>
  >("/admin/reports", {
    params,
  });

  return data;
}

// Preia detaliile rapoartelor pentru un anumit element.
export async function getReportGroup(
  targetType: ReportTargetType,
  targetId: number
): Promise<AdminReportGroupDetails> {
  const { data } =
    await httpClient.get<AdminReportGroupDetails>(
      `/admin/reports/${targetType}/${targetId}`
    );

  return data;
}

// Rezolva sau respinge rapoartele deschise ale unui element.
export async function closeReports(
  targetType: ReportTargetType,
  targetId: number,
  request: CloseReportRequest
): Promise<void> {
  await httpClient.post(
    `/admin/reports/${targetType}/${targetId}/close`,
    request
  );
}
