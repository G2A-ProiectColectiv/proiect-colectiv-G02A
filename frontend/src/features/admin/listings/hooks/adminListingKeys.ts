import type { AdminListingsParams } from "../types";

/** Cheile de cache ale anunturilor din panoul de administrare. */
export const adminListingKeys = {
  all: ["admin", "listings"] as const,
  list: (params: AdminListingsParams) => ["admin", "listings", "list", params] as const,
  detail: (id: number) => ["admin", "listings", "detail", id] as const,
};
