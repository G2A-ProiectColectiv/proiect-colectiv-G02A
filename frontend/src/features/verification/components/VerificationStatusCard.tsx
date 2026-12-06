import type {
  VerificationStatus,
  VerificationStatusDto,
} from "../types";

import { RejectionNote } from "./RejectionNote";
import styles from "./VerificationStatusCard.module.css";

interface VerificationStatusCardProps {
  verification: VerificationStatusDto;
  listingTitle?: string;
}

// Etichetele statusurilor de verificare.
const STATUS_LABELS: Record<VerificationStatus, string> = {
  NOT_SUBMITTED: "Nedepusă",
  PENDING: "În așteptare",
  APPROVED: "Aprobată",
  REJECTED: "Respinsă",
  REVOKED: "Retrasă",
};

// Clasele CSS asociate fiecarui status.
const STATUS_STYLES: Record<VerificationStatus, string> = {
  NOT_SUBMITTED: styles.notSubmitted,
  PENDING: styles.pending,
  APPROVED: styles.approved,
  REJECTED: styles.rejected,
  REVOKED: styles.revoked,
};

// Mesajele explicative pentru fiecare status.
const STATUS_DESCRIPTIONS: Record<VerificationStatus, string> = {
  NOT_SUBMITTED:
    "Nu ai depus încă documentele necesare verificării.",

  PENDING:
    "Documentele tale sunt în curs de verificare.",

  APPROVED:
    "Verificarea a fost aprobată.",

  REJECTED:
    "Documentele depuse nu au îndeplinit condițiile de verificare.",

  REVOKED:
    "Verificarea a fost retrasă.",
};

// Formateaza o data in limba romana.
function formatDate(value: string): string {
  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return "Dată indisponibilă";
  }

  return new Intl.DateTimeFormat("ro-RO", {
    day: "2-digit",
    month: "long",
    year: "numeric",
  }).format(date);
}

// Afiseaza informatiile despre starea unei verificari.
export function VerificationStatusCard({
                                         verification,
                                         listingTitle,
                                       }: VerificationStatusCardProps) {
  const {
    type,
    status,
    createdAt,
    decidedAt,
    expiresAt,
    rejectionReason,
    adminComment,
    nextStep,
  } = verification;

  const title =
    type === "IDENTITY"
      ? "Verificarea identității"
      : "Verificarea proprietății";

  return (
    <section className={styles.card}>
      <div className={styles.header}>
        <div className={styles.heading}>
          <h2 className={styles.title}>
            {title}
          </h2>

          {type === "PROPERTY" && listingTitle && (
            <p className={styles.listingTitle}>
              {listingTitle}
            </p>
          )}
        </div>

        <span
          className={`${styles.badge} ${STATUS_STYLES[status]}`}
        >
          {STATUS_LABELS[status]}
        </span>
      </div>

      <p className={styles.description}>
        {STATUS_DESCRIPTIONS[status]}
      </p>

      {(createdAt || decidedAt || expiresAt) && (
        <dl className={styles.details}>
          {createdAt && (
            <div className={styles.detail}>
              <dt>Data depunerii</dt>
              <dd>{formatDate(createdAt)}</dd>
            </div>
          )}

          {decidedAt && (
            <div className={styles.detail}>
              <dt>Data deciziei</dt>
              <dd>{formatDate(decidedAt)}</dd>
            </div>
          )}

          {expiresAt && (
            <div className={styles.detail}>
              <dt>Data expirării</dt>
              <dd>{formatDate(expiresAt)}</dd>
            </div>
          )}
        </dl>
      )}

      {status === "REJECTED" && (
        <RejectionNote
          reason={rejectionReason}
          comment={adminComment}
        />
      )}

      {status === "REVOKED" && adminComment && (
        <div className={styles.revocationNote}>
          <strong>Motivul retragerii</strong>
          <p>{adminComment}</p>
        </div>
      )}

      {nextStep && (
        <div className={styles.nextStep}>
          <strong>Ce urmează?</strong>
          <p>{nextStep}</p>
        </div>
      )}
    </section>
  );
}
