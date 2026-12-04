import type { SavedSearch } from "../types";
import { SavedSearchCard } from "./SavedSearchCard";
import styles from "./SavedSearchList.module.css";

export function SavedSearchList({ searches }: { searches: SavedSearch[] }) {
  return (
    <ul className={styles.list}>
      {searches.map((search) => (
        <li key={search.id}>
          <SavedSearchCard search={search} />
        </li>
      ))}
    </ul>
  );
}
