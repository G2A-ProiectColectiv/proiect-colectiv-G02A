"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { getUsers } from "../api/adminUsersApi";
import type { AdminUsersParams } from "../types";
import { adminUserKeys } from "./adminUserKeys";

/** O pagina din lista de utilizatori; la schimbarea filtrelor o pastreaza pe cea veche pana vine urmatoarea. */
export function useAdminUsers(params: AdminUsersParams) {
  return useQuery({
    queryKey: adminUserKeys.list(params),
    queryFn: () => getUsers(params),
    placeholderData: keepPreviousData,
  });
}
