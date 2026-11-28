import type { SelfRegisterRole } from "@/features/auth/types";

/** Adminii nu apar in lista, deci rolul unui utilizator din panou e doar TENANT sau LANDLORD. */
export type AdminUserRole = SelfRegisterRole;

/** Un rand din tabel (`AdminUserSummaryDto`), cu numarul de anunturi si de cereri (PADM-03). */
export interface AdminUserSummary {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phone: string | null;
  role: AdminUserRole;
  avatarUrl: string | null;
  createdAt: string;
  listingCount: number;
  requestCount: number;
}

/** Datele complete ale unui utilizator (`AdminUserDto`), folosite la editare. */
export interface AdminUser {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phone: string | null;
  bio: string | null;
  role: AdminUserRole;
  avatarUrl: string | null;
  createdAt: string;
}

/** `AdminUpdateUserRequest`: fara rol si fara parola (ADM-07). */
export interface AdminUpdateUserRequest {
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  bio: string | null;
}

/** Parametrii listei; `page` incepe de la 0, ca in API. */
export interface AdminUsersParams {
  search?: string;
  role?: AdminUserRole;
  sort?: string;
  page: number;
  size: number;
}
