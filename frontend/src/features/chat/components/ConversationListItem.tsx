import Link from "next/link";
import { Avatar } from "@/shared/components/Avatar";
import type { ConversationSummary } from "../types";
import { formatListTime, splitDisplayName } from "../utils/formatters";
import { OnlineDot } from "./OnlineDot";
import { UnreadBadge } from "./UnreadBadge";
import styles from "./ConversationListItem.module.css";

export interface ConversationListItemProps {
  conversation: ConversationSummary;
  active: boolean;
  online: boolean;
}

export function ConversationListItem({ conversation, active, online }: ConversationListItemProps) {
  const { otherParticipant, target, lastMessage, unreadCount, lastMessageAt } = conversation;
  const className = [styles.item, active ? styles.active : "", unreadCount > 0 ? styles.unread : ""]
    .filter(Boolean)
    .join(" ");

  return (
    <li>
      <Link
        href={`/messages/${conversation.id}`}
        className={className}
        aria-current={active ? "page" : undefined}
      >
        <span className={styles.avatar}>
          <Avatar
            {...splitDisplayName(otherParticipant.displayName)}
            avatarUrl={otherParticipant.avatar}
            size="md"
          />
          {online && <OnlineDot />}
        </span>
        <span className={styles.content}>
          <span className={styles.row}>
            <span className={styles.name}>{otherParticipant.displayName}</span>
            {lastMessageAt && (
              <time className={styles.time} dateTime={lastMessageAt}>
                {formatListTime(lastMessageAt)}
              </time>
            )}
          </span>
          <span className={styles.target}>{target.title}</span>
          <span className={styles.row}>
            <span className={styles.preview}>{lastMessage?.body ?? "Niciun mesaj încă"}</span>
            <UnreadBadge count={unreadCount} />
          </span>
        </span>
      </Link>
    </li>
  );
}
