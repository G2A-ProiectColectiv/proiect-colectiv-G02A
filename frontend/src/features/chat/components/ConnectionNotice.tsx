import styles from "./ConnectionNotice.module.css";

export function ConnectionNotice() {
  return (
    <p className={styles.notice} role="status">
      <strong>Conexiunea s-a întrerupt.</strong> Mesajele se trimit în continuare, dar pot ajunge
      mai greu. Reconectăm automat.
    </p>
  );
}
