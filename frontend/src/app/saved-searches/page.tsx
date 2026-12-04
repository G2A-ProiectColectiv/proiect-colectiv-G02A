import type { Metadata } from "next";
import { SavedSearchesView } from "@/features/savedSearches/views/SavedSearchesView";
import styles from "./page.module.css";

export const metadata: Metadata = { title: "Căutările mele" };

export default function SavedSearchesPage() {
  return (
    <div className={styles.page}>
      <SavedSearchesView />
    </div>
  );
}
