import type { ReactNode } from "react";
import styles from "./AdminLayout.module.css";

export interface AdminLayoutProps {
  children: ReactNode;
}

/** Aspectul comun al paginilor de admin, pe toata latimea. Linkurile panoului stau in Navbar. */
export function AdminLayout({ children }: AdminLayoutProps) {
  return <div className={styles.layout}>{children}</div>;
}
