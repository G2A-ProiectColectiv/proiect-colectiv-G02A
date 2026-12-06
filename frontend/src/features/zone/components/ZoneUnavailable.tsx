import { Button } from "@/shared/components/Button";
import { formatRelativeTime } from "../utils/formatters";
import { ZoneIcon } from "./ZoneIcon";
import styles from "./ZoneUnavailable.module.css";

/** Pin tăiat cu un X. */
const UNAVAILABLE_ICON = [
  "M12 21s-7-6.2-7-11a7 7 0 0 1 14 0c0 4.8-7 11-7 11z",
  "m10 8 4 4M14 8l-4 4",
];

const DEFAULT_DESCRIPTION =
  "Serviciul de hărți nu a răspuns. Reîncercăm automat. Restul anunțului funcționează normal.";

export interface ZoneUnavailableProps {
  /** Momentul ultimei încercări a serverului. */
  lastAttemptAt?: string | null;
  /** Textul de sub titlu; implicit, cel pentru serviciul de hărți indisponibil. */
  description?: string;
  /** Când cererea noastră a eșuat (nu calculul de pe server), oferim reîncercarea manuală. */
  onRetry?: () => void;
  retrying?: boolean;
}

/** Starea „Indisponibil”: nu avem încă date despre zonă, dar pagina anunțului merge în continuare. */
export function ZoneUnavailable({
  lastAttemptAt,
  description = DEFAULT_DESCRIPTION,
  onRetry,
  retrying = false,
}: ZoneUnavailableProps) {
  return (
    <div className={styles.card}>
      <span className={styles.icon}>
        <ZoneIcon paths={UNAVAILABLE_ICON} size={24} />
      </span>
      <h3 className={styles.title}>Nu avem date despre zonă deocamdată</h3>
      <p className={styles.text}>{description}</p>
      {lastAttemptAt && (
        <p className={styles.meta}>Ultima încercare: {formatRelativeTime(lastAttemptAt)}</p>
      )}
      {onRetry && (
        <Button variant="secondary" size="sm" onClick={onRetry} loading={retrying}>
          Încearcă din nou
        </Button>
      )}
    </div>
  );
}
