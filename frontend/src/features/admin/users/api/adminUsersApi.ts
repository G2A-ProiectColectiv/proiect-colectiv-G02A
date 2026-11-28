import { httpClient } from "@/shared/api/httpClient";
import type { PageResponse } from "@/shared/types/api";
import type {
  AdminUpdateUserRequest,
  AdminUser,
  AdminUsersParams,
  AdminUserSummary,
} from "../types";

export async function getUsers(params: AdminUsersParams): Promise<PageResponse<AdminUserSummary>> {
  const { data } = await httpClient.get<PageResponse<AdminUserSummary>>("/admin/users", { params });
  return data;
}

export async function getUser(id: number): Promise<AdminUser> {
  const { data } = await httpClient.get<AdminUser>(`/admin/users/${id}`);
  return data;
}

export async function updateUser(id: number, request: AdminUpdateUserRequest): Promise<AdminUser> {
  const { data } = await httpClient.put<AdminUser>(`/admin/users/${id}`, request);
  return data;
}

/** Stergerea anonimizeaza contul (ADM-08); utilizatorul isi pierde imediat accesul. */
export async function deleteUser(id: number): Promise<void> {
  await httpClient.delete(`/admin/users/${id}`);
}
