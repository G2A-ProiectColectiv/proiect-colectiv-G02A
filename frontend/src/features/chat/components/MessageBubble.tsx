import { Icon } from "@/shared/components/Icon";
import { formatTime } from "../utils/formatters";
import styles from "./MessageBubble.module.css";

export interface MessageBubbleProps {
  body: string;
  mine: boolean;
  /** Lipsește cât timp mesajul se trimite. */
  createdAt?: string;
  read?: boolean;
}

/** Mesajul se afișează ca text simplu, niciodată ca HTML (NF-24). */
export function MessageBubble({ body, mine, createdAt, read = false }: MessageBubbleProps) {
  return (
    <div className={`${styles.bubble} ${mine ? styles.mine : styles.theirs}`}>
      <p className={styles.body}>{body}</p>
      <span className={styles.meta}>
        {createdAt ? <time dateTime={createdAt}>{formatTime(createdAt)}</time> : "se trimite..."}
        {mine && createdAt && (
          <span className={styles.status}>
            <Icon name={read ? "check-double" : "check"} size={14} />
            {read ? "Citit" : "Trimis"}
          </span>
        )}
      </span>
    </div>
  );
}
