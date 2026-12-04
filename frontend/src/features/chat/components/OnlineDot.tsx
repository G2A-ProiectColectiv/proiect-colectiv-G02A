import styles from "./OnlineDot.module.css";

/** Punctul verde din colțul avatarului; părintele trebuie să fie `position: relative`. */
export function OnlineDot() {
  return <span className={styles.dot} role="img" aria-label="Online" />;
}
