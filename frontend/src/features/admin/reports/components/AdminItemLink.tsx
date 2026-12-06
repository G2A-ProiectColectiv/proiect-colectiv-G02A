import Link from "next/link";

import type { ReportTargetType } from "@/features/reports/types";

import styles from "./AdminItemLink.module.css";

interface AdminItemLinkProps {
  targetType: ReportTargetType;
  targetId: number;
}

// Genereaza linkul catre pagina administrativa a elementului.
export function AdminItemLink({
                                targetType,
                                targetId,
                              }: AdminItemLinkProps) {
  const href =
    targetType === "LISTING"
      ? `/admin/listings/${targetId}`
      : `/admin/requests/${targetId}`;

  const label =
    targetType === "LISTING"
      ? "Vezi anunțul"
      : "Vezi cererea";

  return (
    <Link href={href} className={styles.link}>
      {label}
    </Link>
  );
}
