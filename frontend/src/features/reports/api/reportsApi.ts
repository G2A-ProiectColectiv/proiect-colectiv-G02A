import { httpClient } from "@/shared/api/httpClient";
import type { CreateReportRequest } from "../types";

// Trimite raportul utilizatorului catre backend.
export async function createReport(
  request: CreateReportRequest
): Promise<void> {
  await httpClient.post("/reports", request);
}
