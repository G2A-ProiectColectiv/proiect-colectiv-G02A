import type { CSSProperties } from "react";
import { getCategoryMeta } from "../constants/categories";
import type { CategorizedPlace } from "../types";
import { toMinutes } from "../utils/formatters";
import styles from "./PlacesList.module.css";

export interface PlacesListProps {
  /** Locurile din categoriile bifate. */
  places: CategorizedPlace[];
  selectedPlaceId: number | null;
  onSelectPlace: (place: CategorizedPlace) => void;
}

/** „Locuri din apropiere”: toate locurile de pe hartă, ordonate după timpul pe jos. */
export function PlacesList({ places, selectedPlaceId, onSelectPlace }: PlacesListProps) {
  const sorted = [...places].sort((a, b) => a.walkS - b.walkS);

  return (
    <section className={styles.panel} aria-labelledby="nearby-places-list">
      <h4 id="nearby-places-list" className={styles.title}>
        Locuri din apropiere
      </h4>

      {sorted.length === 0 ? (
        <p className={styles.empty}>Bifează o categorie ca să vezi locurile ei.</p>
      ) : (
        <ul className={styles.list}>
          {sorted.map((place) => {
            const meta = getCategoryMeta(place.category);
            const selected = place.id === selectedPlaceId;
            return (
              <li key={place.id}>
                <button
                  type="button"
                  className={[styles.item, selected ? styles.selected : ""].join(" ")}
                  style={{ "--category-color": meta.color } as CSSProperties}
                  aria-pressed={selected}
                  onClick={() => onSelectPlace(place)}
                >
                  <span className={styles.dot} aria-hidden="true" />
                  <span className={styles.text}>
                    <span className={styles.name}>{place.name}</span>
                    <span className={styles.meta}>
                      {meta.shortLabel} · {place.type.toLocaleLowerCase("ro-RO")}
                    </span>
                  </span>
                  <span className={styles.time}>{toMinutes(place.walkS)} min</span>
                </button>
              </li>
            );
          })}
        </ul>
      )}
    </section>
  );
}
