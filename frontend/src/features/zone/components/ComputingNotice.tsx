import { Spinner } from "@/shared/components/Spinner";
import styles from "./ComputingNotice.module.css";

const SKELETON_GROUPS = 3;
const SKELETON_ROWS = 3;

/** Starea „Se calculează…” (ZONA-06): rezultatele vin automat, fără reîncărcarea paginii. */
export function ComputingNotice() {
  return (
    <div className={styles.card} role="status" aria-live="polite">
      <div className={styles.banner}>
        <Spinner size="sm" decorative />
        <div>
          <p className={styles.title}>Se calculează…</p>
          <p className={styles.text}>
            Pregătim locurile din jurul locuinței. Durează de obicei sub un minut.
          </p>
        </div>
      </div>

      <div className={styles.skeleton} aria-hidden="true">
        {Array.from({ length: SKELETON_GROUPS }, (_, group) => (
          <div key={group} className={styles.group}>
            <span className={`${styles.bar} ${styles.heading}`} />
            {Array.from({ length: SKELETON_ROWS }, (_, row) => (
              <div key={row} className={styles.row}>
                <span className={`${styles.bar} ${styles.long}`} />
                <span className={`${styles.bar} ${styles.short}`} />
              </div>
            ))}
          </div>
        ))}
      </div>
    </div>
  );
}
