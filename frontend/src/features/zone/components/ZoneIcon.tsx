import styles from "./ZoneIcon.module.css";

export interface ZoneIconProps {
  /** Formele din `utils/categoryIcons.ts`. */
  paths: string[];
  size?: number;
  className?: string;
}

/** Iconiță decorativă pentru categorii și moduri de deplasare (textul din jur dă înțelesul). */
export function ZoneIcon({ paths, size = 18, className }: ZoneIconProps) {
  return (
    <svg
      className={[styles.icon, className ?? ""].filter(Boolean).join(" ")}
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
      focusable="false"
    >
      {paths.map((d) => (
        <path key={d} d={d} />
      ))}
    </svg>
  );
}
