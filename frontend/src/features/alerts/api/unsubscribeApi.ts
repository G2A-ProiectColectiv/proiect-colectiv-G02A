import { httpClient } from "@/shared/api/httpClient";

/* Endpoint-uri publice (vezi `api-endpoints-faza-B.md`, secțiunea 7). */
const URL = "/alerts/unsubscribe";

export interface UnsubscribePreview {
  searchName: string;
}

/** Doar arată pentru ce căutare se oprește alerta; nu schimbă nimic. */
export async function getUnsubscribePreview(token: string): Promise<UnsubscribePreview> {
  const { data } = await httpClient.get<UnsubscribePreview>(URL, { params: { token } });
  return data;
}

export async function unsubscribe(token: string): Promise<void> {
  await httpClient.post(URL, null, { params: { token } });
}
