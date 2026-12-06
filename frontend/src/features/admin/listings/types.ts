import type {
  Currency,
  ListingDetails,
  ListingOwner,
  ListingStatus,
} from "@/features/listings/types";
import type { BlockReason } from "@/shared/types/moderation";

/** Adminul vede toate statusurile, inclusiv BLOCKED si DELETED. */
export type AdminListingStatus = ListingStatus;

/** Proprietarul din tabelul adminului (`AdminListingSummaryDto`). */
export interface AdminListingOwner {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
}

/** Un rand din tabelul „Anunturi" (`AdminListingSummaryDto`). */
export interface AdminListingSummary {
  id: number;
  title: string;
  owner: AdminListingOwner;
  city: string;
  price: number;
  currency: Currency;
  status: AdminListingStatus;
  createdAt: string;
  openReports: number;
}

/**
 * `AdminListingDetailsDto`: anuntul asa cum il vede un vizitator, plus datele interne
 * (status, ultima modificare, motivul blocarii). Proprietarul are si emailul.
 */
export interface AdminListingDetails extends Omit<ListingDetails, "status" | "owner"> {
  status: AdminListingStatus;
  owner: ListingOwner & { email: string };
  blockReason: BlockReason | null;
  blockComment: string | null;
  blockedAt: string | null;
}

/** Parametrii listei; `page` incepe de la 0, ca in API. */
export interface AdminListingsParams {
  title?: string;
  owner?: string;
  city?: string;
  status?: AdminListingStatus;
  sort?: string;
  hasOpenReports?: boolean;
  page: number;
  size: number;
}
