import type { CSSProperties } from "react";
import { Icon } from "@/shared/components/Icon";
import { getCategoryMeta } from "../constants/categories";
import type { PlaceCategory } from "../types";
import styles from "./CategoryToggles.module.css";

export interface CategoryTogglesProps {
  categories: PlaceCategory[];
  hiddenCategories: PlaceCategory[];
  onToggle: (category: PlaceCategory) => void;
  onShowAll: () => void;
}

/** Bifele care afișează sau ascund categoriile pe hartă (TRASEU-02). */
export function CategoryToggles({
  categories,
  hiddenCategories,
  onToggle,
  onShowAll,
}: CategoryTogglesProps) {
  const allVisible = hiddenCategories.length === 0;

  return (
    <div className={styles.toggles} role="group" aria-label="Categorii afișate pe hartă">
      <button
        type="button"
        className={[styles.toggle, styles.all, allVisible ? styles.on : ""].join(" ")}
        aria-pressed={allVisible}
        onClick={onShowAll}
      >
        Toate
      </button>

      {categories.map((category) => {
        const meta = getCategoryMeta(category);
        const visible = !hiddenCategories.includes(category);
        return (
          <button
            key={category}
            type="button"
            className={[styles.toggle, visible ? styles.on : ""].join(" ")}
            style={{ "--category-color": meta.color } as CSSProperties}
            aria-pressed={visible}
            onClick={() => onToggle(category)}
          >
            <span className={styles.box} aria-hidden="true">
              {visible && <Icon name="check" size={12} />}
            </span>
            <span className={styles.dot} aria-hidden="true" />
            {meta.shortLabel}
          </button>
        );
      })}
    </div>
  );
}
