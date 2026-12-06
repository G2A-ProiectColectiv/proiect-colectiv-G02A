import { Button } from "@/shared/components/Button";
import { Icon } from "@/shared/components/Icon";
import { Spinner } from "@/shared/components/Spinner";
import { routeDirectionsUrl } from "@/shared/map";
import { TRAVEL_MODE_META } from "../constants/categories";
import type { CategorizedPlace, RouteResult, TravelMode } from "../types";
import { formatDistance, formatDuration } from "../utils/formatters";
import styles from "./RouteInfoBar.module.css";

export interface RouteInfoBarProps {
  /** Locuința: originea traseului. */
  origin: [number, number];
  place: CategorizedPlace;
  mode: TravelMode;
  route: RouteResult | undefined;
  loading: boolean;
  error: boolean;
  onRetry: () => void;
}

/** Timpul, distanța și linkul către Google Maps pentru traseul ales (TRASEU-03, TRASEU-06). */
export function RouteInfoBar({
  origin,
  place,
  mode,
  route,
  loading,
  error,
  onRetry,
}: RouteInfoBarProps) {
  const modeMeta = TRAVEL_MODE_META[mode];
  const googleUrl = routeDirectionsUrl(
    origin,
    [place.latitude, place.longitude],
    modeMeta.googleMode,
  );

  if (error) {
    return (
      <div className={styles.error} role="alert">
        <p className={styles.errorText}>
          <Icon name="alert" size={16} />
          <span>
            <strong>Nu am putut calcula traseul.</strong> Încearcă din nou sau deschide direcțiile
            direct în Google Maps.
          </span>
        </p>
        <div className={styles.errorActions}>
          <Button size="sm" onClick={onRetry}>
            Încearcă din nou
          </Button>
          <a className={styles.link} href={googleUrl} target="_blank" rel="noopener noreferrer">
            Deschide în Google Maps
          </a>
        </div>
      </div>
    );
  }

  if (loading || !route) {
    return (
      <div className={styles.loading} role="status" aria-live="polite">
        <p className={styles.loadingText}>
          <Spinner size="sm" decorative />
          Calculăm traseul până la {place.name}…
        </p>
        <div className={styles.skeleton} aria-hidden="true">
          <span />
          <span />
          <span />
        </div>
      </div>
    );
  }

  return (
    <div className={styles.bar} aria-live="polite">
      <div className={styles.summary}>
        <span className={styles.destination}>Până la {place.name}</span>
        <span className={styles.duration}>{formatDuration(route.durationS)}</span>
      </div>
      <span className={styles.distance}>
        {formatDistance(route.distanceM)} {modeMeta.suffix}
      </span>
      <a className={styles.link} href={googleUrl} target="_blank" rel="noopener noreferrer">
        Deschide traseul în Google Maps
        <Icon name="arrow-right" size={16} />
      </a>
    </div>
  );
}
