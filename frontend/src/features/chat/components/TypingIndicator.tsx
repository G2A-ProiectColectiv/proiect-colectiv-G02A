import styles from "./TypingIndicator.module.css";

export interface TypingIndicatorProps {
  /** Numele întreg; afișăm doar prenumele. */
  name: string;
}

export function TypingIndicator({ name }: TypingIndicatorProps) {
  return (
    <p className={styles.indicator} role="status">
      <span className={styles.dots} aria-hidden="true">
        <span />
        <span />
        <span />
      </span>
      <span className={styles.text}>{name.split(" ")[0]} scrie...</span>
    </p>
  );
}
