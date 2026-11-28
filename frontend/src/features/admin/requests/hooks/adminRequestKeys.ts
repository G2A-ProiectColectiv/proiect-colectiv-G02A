import type { AdminRequestsParams } from "../types";

/** Cheile de cache ale cererilor din panoul de administrare. */
export const adminRequestKeys = {
  all: ["admin", "requests"] as const,
  list: (params: AdminRequestsParams) => ["admin", "requests", "list", params] as const,
  detail: (id: number) => ["admin", "requests", "detail", id] as const,
};
