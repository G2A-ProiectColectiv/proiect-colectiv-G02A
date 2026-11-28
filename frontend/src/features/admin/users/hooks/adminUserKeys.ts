import type { AdminUsersParams } from "../types";

/** Cheile de cache ale utilizatorilor din panoul de administrare. */
export const adminUserKeys = {
  all: ["admin", "users"] as const,
  list: (params: AdminUsersParams) => ["admin", "users", "list", params] as const,
  detail: (id: number) => ["admin", "users", "detail", id] as const,
};
