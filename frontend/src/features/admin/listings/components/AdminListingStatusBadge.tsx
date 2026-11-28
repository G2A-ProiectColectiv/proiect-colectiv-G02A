import type { AdminListingStatus } from "../types";
import styles from "./AdminListingStatusBadge.module.css";

export const ADMIN_LISTING_STATUS_LABELS: Record<AdminListingStatus, string> = {
  ACTIVE: "Activ",
  RENTED: "Închiriat",
  UNAVAILABLE: "Indisponibil",
  BLOCKED: "Blocat",
  DELETED: "Șters",
};

export interface AdminListingStatusBadgeProps {
  status: AdminListingStatus;
}

/** Statusul unui anunt, inclusiv „Blocat" (pe care il vede doar adminul in aceasta etapa). */
export function AdminListingStatusBadge({ status }: AdminListingStatusBadgeProps) {
  return (
    <span className={`${styles.badge} ${styles[status]}`}>
      {ADMIN_LISTING_STATUS_LABELS[status]}
    </span>
  );
}
