import type { NearbyPlace } from "../types";
import { formatDistance, toMinutes } from "../utils/formatters";
import styles from "./PlaceRow.module.css";

export interface PlaceRowProps {
  place: NearbyPlace;
  selected: boolean;
  /** Click → locul devine cel ales, iar harta arată traseul până la el. */
  onSelect: () => void;
}

/** Un loc din blocul categoriei: nume, tip, timpul și distanța pe jos. */
export function PlaceRow({ place, selected, onSelect }: PlaceRowProps) {
  return (
    <button
      type="button"
      className={[styles.row, selected ? styles.selected : ""].filter(Boolean).join(" ")}
      onClick={onSelect}
      aria-pressed={selected}
      aria-label={`${place.name}, ${place.type}: ${toMinutes(place.walkS)} minute pe jos, ${formatDistance(place.walkM)}. Arată traseul pe hartă.`}
    >
      <span className={styles.main}>
        <span className={styles.name}>{place.name}</span>
        <span className={styles.type}>{place.type}</span>
      </span>
      <span className={styles.metrics}>
        <span className={styles.time}>{toMinutes(place.walkS)} min pe jos</span>
        <span className={styles.distance}>{formatDistance(place.walkM)}</span>
      </span>
    </button>
  );
}
