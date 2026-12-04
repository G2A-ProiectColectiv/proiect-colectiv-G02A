import { Button } from "@/shared/components/Button";
import type { ReadOnlyReason } from "../types";
import styles from "./ReadOnlyNotice.module.css";

export interface ReadOnlyNoticeProps {
  reason: ReadOnlyReason | null;
  unblocking: boolean;
  onUnblock: () => void;
}

/** Ia locul câmpului de scris când conversația este doar pentru citire. */
export function ReadOnlyNotice({ reason, unblocking, onUnblock }: ReadOnlyNoticeProps) {
  return (
    <div className={styles.notice}>
      {reason === "USER_DELETED" && (
        <p className={styles.text}>
          Contul acestui utilizator a fost șters. Mesajele rămân, dar nu mai poți răspunde.
        </p>
      )}
      {reason === "BLOCKED_BY_ME" && (
        <div className={styles.blocked}>
          <p className={styles.text}>Ai blocat acest utilizator. Nu vă mai puteți scrie.</p>
          <Button variant="secondary" size="sm" loading={unblocking} onClick={onUnblock}>
            Deblochează
          </Button>
        </div>
      )}
      <div className={styles.disabled}>Mesajele sunt dezactivate</div>
    </div>
  );
}
