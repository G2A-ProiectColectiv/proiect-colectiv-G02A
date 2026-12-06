import Link from "next/link";

import styles from "./IdentityBadge.module.css";

interface IdentityBadgeProps {
  verified: boolean;
}

// Afiseaza insigna daca identitatea utilizatorului este verificata.
export function IdentityBadge({
                                verified,
                              }: IdentityBadgeProps) {
  if (!verified) {
    return null;
  }

  return (
    <Link
      href="/how-we-verify"
      className={styles.badge}
      title="Identitatea proprietarului a fost verificată."
      aria-label="Identitate verificată. Află cum realizăm verificările."
    >
      <svg
        className={styles.icon}
        width="18"
        height="18"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        strokeWidth="2"
        strokeLinecap="round"
        strokeLinejoin="round"
        aria-hidden="true"
      >
        <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
        <circle cx="9" cy="7" r="4" />
        <path d="m16 11 2 2 4-4" />
      </svg>

      <span>Identitate verificată</span>
    </Link>
  );
}
