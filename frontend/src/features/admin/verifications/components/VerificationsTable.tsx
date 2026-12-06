import Link from "next/link";

import {
  DataTable,
  type DataTableColumn,
} from "@/shared/components/DataTable";

import { formatDate } from "@/features/listings/utils/formatters";

import type {
  VerificationType,
  VerificationStatus,
} from "@/features/verification/types";

import type { AdminVerificationSummary } from "../types";

import styles from "./VerificationsTable.module.css";

interface VerificationsTableProps {
  verifications: AdminVerificationSummary[];
  busy?: boolean;
}

// Etichetele tipurilor de verificare.
const TYPE_LABELS: Record<VerificationType, string> = {
  IDENTITY: "Identitate",
  PROPERTY: "Proprietate",
};

// Etichetele statusurilor de verificare.
const STATUS_LABELS: Record<VerificationStatus, string> = {
  NOT_SUBMITTED: "Nedepusă",
  PENDING: "În așteptare",
  APPROVED: "Aprobată",
  REJECTED: "Respinsă",
  REVOKED: "Retrasă",
};

// Clasele CSS asociate statusurilor.
const STATUS_STYLES: Record<VerificationStatus, string> = {
  NOT_SUBMITTED: styles.notSubmitted,
  PENDING: styles.pending,
  APPROVED: styles.approved,
  REJECTED: styles.rejected,
  REVOKED: styles.revoked,
};

// Afiseaza cererile de verificare in tabelul administrativ.
export function VerificationsTable({
                                     verifications,
                                     busy = false,
                                   }: VerificationsTableProps) {
  const columns: DataTableColumn<AdminVerificationSummary>[] = [
    {
      key: "id",
      header: "ID",
      render: (verification) => (
        <span className={styles.identifier}>
          #{verification.id}
        </span>
      ),
    },
    {
      key: "applicant",
      header: "Proprietar",
      render: (verification) => (
        <div className={styles.applicant}>
          <span className={styles.applicantName}>
            {verification.applicant.firstName}{" "}
            {verification.applicant.lastName}
          </span>

          <span className={styles.applicantEmail}>
            {verification.applicant.email}
          </span>
        </div>
      ),
    },
    {
      key: "type",
      header: "Tip",
      render: (verification) => (
        <span className={styles.type}>
          {TYPE_LABELS[verification.type]}
        </span>
      ),
    },
    {
      key: "listing",
      header: "Anunț",
      render: (verification) =>
        verification.listingId !== null ? (
          <Link
            href={`/admin/listings/${verification.listingId}`}
            className={styles.listingLink}
          >
            {verification.listingTitle ??
              `Anunț #${verification.listingId}`}
          </Link>
        ) : (
          <span className={styles.muted}>—</span>
        ),
    },
    {
      key: "status",
      header: "Status",
      render: (verification) => (
        <span
          className={`${styles.badge} ${
            STATUS_STYLES[verification.status]
          }`}
        >
          {STATUS_LABELS[verification.status]}
        </span>
      ),
    },
    {
      key: "createdAt",
      header: "Data depunerii",
      render: (verification) =>
        formatDate(verification.createdAt),
    },
    {
      key: "actions",
      header: "Acțiuni",
      showLabelOnMobile: false,
      render: (verification) => (
        <Link
          href={`/admin/verifications/${verification.id}`}
          className={styles.open}
          aria-label={`Deschide verificarea ${verification.id}`}
        >
          Deschide
        </Link>
      ),
    },
  ];

  return (
    <DataTable
      caption="Cererile de verificare ale proprietarilor"
      columns={columns}
      rows={verifications}
      getRowKey={(verification) => verification.id}
      busy={busy}
      emptyState={
        <div className={styles.empty}>
          <p>Nu există cereri de verificare.</p>
        </div>
      }
    />
  );
}
