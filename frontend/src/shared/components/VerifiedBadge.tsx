import Link from "next/link";

import styles from "./VerifiedBadge.module.css";

interface VerifiedBadgeProps {
  verified: boolean;
}

// Afiseaza insigna doar pentru anunturile verificate.
export function VerifiedBadge({
                                verified,
                              }: VerifiedBadgeProps) {
  if (!verified) {
    return null;
  }

  return (
    <Link
      href="/how-we-verify"
      className={styles.badge}
      title="Identitatea proprietarului și proprietatea au fost verificate."
      aria-label="Anunț verificat. Află cum verificăm anunțurile."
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
        <path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11Z" />
        <path d="m9 12 2 2 4-4" />
      </svg>

      <span>Anunț verificat</span>
    </Link>
  );
}
