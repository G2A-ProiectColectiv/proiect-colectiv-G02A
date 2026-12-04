import styles from "./UnreadBadge.module.css";

export interface UnreadBadgeProps {
  count: number;
}

export function UnreadBadge({ count }: UnreadBadgeProps) {
  if (count <= 0) return null;

  return (
    <span className={styles.badge}>
      <span aria-hidden="true">{count > 99 ? "99+" : count}</span>
      <span className={styles.srOnly}>
        {count === 1 ? "un mesaj necitit" : `${count} mesaje necitite`}
      </span>
    </span>
  );
}
