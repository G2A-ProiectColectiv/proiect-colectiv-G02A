"use client";

import type { ReactNode } from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { ADMIN_MENU } from "./adminMenu";
import styles from "./AdminLayout.module.css";

export interface AdminLayoutProps {
  children: ReactNode;
}

function isActive(href: string, pathname: string): boolean {
  return pathname === href || pathname.startsWith(`${href}/`);
}

/** Aspectul comun al panoului: meniu lateral (pe telefon, deasupra) si continutul paginii. */
export function AdminLayout({ children }: AdminLayoutProps) {
  const pathname = usePathname();

  return (
    <div className={styles.layout}>
      <aside className={styles.sidebar}>
        <p className={styles.heading}>Administrare</p>
        <nav aria-label="Meniul administratorului">
          <ul className={styles.menu}>
            {ADMIN_MENU.map((item) => {
              const active = isActive(item.href, pathname);
              return (
                <li key={item.href}>
                  <Link
                    href={item.href}
                    className={`${styles.link} ${active ? styles.active : ""}`}
                    aria-current={active ? "page" : undefined}
                  >
                    {item.label}
                  </Link>
                </li>
              );
            })}
          </ul>
        </nav>
      </aside>

      <div className={styles.content}>{children}</div>
    </div>
  );
}
