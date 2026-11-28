"use client";

import { useQuery } from "@tanstack/react-query";
import { getUser } from "../api/adminUsersApi";
import { adminUserKeys } from "./adminUserKeys";

/** Un utilizator, pentru formularul de editare. Fara `id` nu se face nicio cerere. */
export function useAdminUser(id: number | null) {
  return useQuery({
    queryKey: adminUserKeys.detail(id ?? 0),
    queryFn: () => getUser(id as number),
    enabled: id !== null,
    // Formularul trebuie sa porneasca de la datele curente, nu de la cele din cache.
    staleTime: 0,
  });
}
