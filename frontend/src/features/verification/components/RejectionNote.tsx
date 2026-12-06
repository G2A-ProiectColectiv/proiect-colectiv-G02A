import type { RejectionReason } from "../types";
import styles from "./RejectionNote.module.css";

interface RejectionNoteProps {
  reason: RejectionReason | null;
  comment: string | null;
}

// Etichetele motivelor de respingere.
const REJECTION_REASON_LABELS: Record<RejectionReason, string> = {
  ILLEGIBLE: "Document ilizibil",
  DIFFERENT_NAME: "Numele nu corespunde",
  DIFFERENT_ADDRESS: "Adresa nu corespunde",
  EXPIRED_DOCUMENT: "Document expirat",
  OTHER: "Alt motiv",
};

// Afiseaza motivul respingerii si observatiile administratorului.
export function RejectionNote({
                                reason,
                                comment,
                              }: RejectionNoteProps) {
  return (
    <div className={styles.note}>
      <h3 className={styles.title}>
        Motivul respingerii
      </h3>

      <p className={styles.reason}>
        {reason
          ? REJECTION_REASON_LABELS[reason]
          : "Motiv nespecificat"}
      </p>

      {comment && (
        <div className={styles.commentSection}>
          <span className={styles.label}>
            Observațiile administratorului:
          </span>

          <p className={styles.comment}>
            {comment}
          </p>
        </div>
      )}
    </div>
  );
}
