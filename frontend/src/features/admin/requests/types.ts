import type {
  Currency,
  RentalRequestDetails,
  RequestStatus,
  RequestTenant,
} from "@/features/rentalRequests/types";
import type { BlockReason } from "@/shared/types/moderation";

/** Adminul vede toate statusurile, inclusiv BLOCKED si DELETED. */
export type AdminRequestStatus = RequestStatus;

/** Chiriasul din tabelul adminului (`AdminRequestSummaryDto`). */
export interface AdminRequestTenant {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
}

/** Un rand din tabelul „Cereri" (`AdminRequestSummaryDto`). */
export interface AdminRequestSummary {
  id: number;
  title: string;
  tenant: AdminRequestTenant;
  city: string;
  budgetMin: number;
  budgetMax: number;
  currency: Currency;
  status: AdminRequestStatus;
  createdAt: string;
  openReports: number;
}

/**
 * `AdminRequestDetailsDto`: cererea asa cum o vede un proprietar, plus datele interne
 * (status, ultima modificare, motivul blocarii). Chiriasul are si emailul.
 */
export interface AdminRequestDetails extends Omit<RentalRequestDetails, "status" | "tenant"> {
  status: AdminRequestStatus;
  tenant: RequestTenant & { email: string };
  blockReason: BlockReason | null;
  blockComment: string | null;
  blockedAt: string | null;
}

/** Parametrii listei; `page` incepe de la 0, ca in API. */
export interface AdminRequestsParams {
  title?: string;
  /** Chiriasul: nume sau email. */
  owner?: string;
  city?: string;
  status?: AdminRequestStatus;
  sort?: string;
  hasOpenReports?: boolean;
  page: number;
  size: number;
}
