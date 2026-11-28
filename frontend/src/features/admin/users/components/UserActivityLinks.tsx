import Link from "next/link";
import { isAdminPageAvailable } from "../../layout/adminMenu";
import type { AdminUserSummary } from "../types";
import styles from "./UserActivityLinks.module.css";

export interface UserActivityLinksProps {
  user: Pick<AdminUserSummary, "email" | "listingCount" | "requestCount">;
}

interface ActivityItem {
  label: string;
  count: number;
  href: string;
}

/**
 * Numarul de anunturi si de cereri ale utilizatorului. Sunt linkuri catre paginile din etapele
 * 2.2 si 2.3 doar cand acele pagini au intrare in meniu; pana atunci raman text simplu.
 */
export function UserActivityLinks({ user }: UserActivityLinksProps) {
  const items: ActivityItem[] = [
    { label: "Anunțuri", count: user.listingCount, href: "/admin/listings" },
    { label: "Cereri", count: user.requestCount, href: "/admin/requests" },
  ];

  return (
    <ul className={styles.list}>
      {items.map((item) => (
        <li key={item.href}>
          {isAdminPageAvailable(item.href) && item.count > 0 ? (
            <Link
              href={`${item.href}?owner=${encodeURIComponent(user.email)}`}
              className={styles.link}
            >
              {item.label}: <strong>{item.count}</strong>
            </Link>
          ) : (
            <span className={styles.text}>
              {item.label}: <strong>{item.count}</strong>
            </span>
          )}
        </li>
      ))}
    </ul>
  );
}