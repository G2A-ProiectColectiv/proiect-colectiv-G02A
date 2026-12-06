import type { CSSProperties } from "react";
import { Icon } from "@/shared/components/Icon";
import { getCategoryMeta } from "../constants/categories";
import type { CategorizedPlace, CategoryPlaces } from "../types";
import { getCategoryIconPaths } from "../utils/categoryIcons";
import { formatDistance, formatRadius } from "../utils/formatters";
import { PlaceRow } from "./PlaceRow";
import { ZoneIcon } from "./ZoneIcon";
import styles from "./CategoryBlock.module.css";

export interface CategoryBlockProps {
  group: CategoryPlaces;
  selectedPlaceId: number | null;
  onSelectPlace: (place: CategorizedPlace) => void;
}

/** O categorie: titlul, raza folosită și cele mai apropiate 3 locuri (ZONA-02, ZONA-04). */
export function CategoryBlock({ group, selectedPlaceId, onSelectPlace }: CategoryBlockProps) {
  const meta = getCategoryMeta(group.category);
  const headingId = `nearby-category-${group.category}`;
  const colors = { "--category-color": meta.color, "--category-tint": meta.tint } as CSSProperties;

  return (
    <section className={styles.block} style={colors} aria-labelledby={headingId}>
      <header className={styles.header}>
        <span className={styles.icon}>
          <ZoneIcon paths={getCategoryIconPaths(group.category)} size={18} />
        </span>
        <h3 id={headingId} className={styles.title}>
          {meta.label}
        </h3>
        <span className={styles.radius}>{formatRadius(group.radiusM)}</span>
      </header>

      {group.places.length === 0 ? (
        <p className={styles.empty}>
          <Icon name="alert" size={16} />
          Nu am găsit nimic în {formatDistance(group.radiusM)}.
        </p>
      ) : (
        <ul className={styles.list}>
          {group.places.map((place) => (
            <li key={place.id}>
              <PlaceRow
                place={place}
                selected={place.id === selectedPlaceId}
                onSelect={() => onSelectPlace({ ...place, category: group.category })}
              />
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
