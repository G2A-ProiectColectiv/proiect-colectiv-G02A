"use client";

import { Fragment, useLayoutEffect, useRef } from "react";
import { Button } from "@/shared/components/Button";
import type { Message } from "../types";
import { formatDayLabel } from "../utils/formatters";
import { MessageBubble } from "./MessageBubble";
import styles from "./MessageList.module.css";

export interface MessageListProps {
  /** Ordonate de la cel mai vechi la cel mai nou. */
  messages: Message[];
  currentUserId: number;
  readOnly: boolean;
  /** Textul mesajului care tocmai se trimite. */
  pendingBody?: string;
  hasOlder: boolean;
  loadingOlder: boolean;
  onLoadOlder: () => void;
}

export function MessageList({
  messages,
  currentUserId,
  readOnly,
  pendingBody,
  hasOlder,
  loadingOlder,
  onLoadOlder,
}: MessageListProps) {
  const listRef = useRef<HTMLDivElement>(null);
  /** Distanța față de capăt, reținută cât se încarcă mesaje mai vechi. */
  const fromBottom = useRef<number | null>(null);
  const newestId = messages.at(-1)?.id;
  const oldestId = messages[0]?.id;

  // Un mesaj nou duce lista la capăt.
  useLayoutEffect(() => {
    const list = listRef.current;
    if (list) list.scrollTop = list.scrollHeight;
  }, [newestId, pendingBody]);

  // Mesajele mai vechi se adaugă deasupra fără să sară ce citește utilizatorul.
  useLayoutEffect(() => {
    const list = listRef.current;
    if (list && fromBottom.current !== null) {
      list.scrollTop = list.scrollHeight - fromBottom.current;
      fromBottom.current = null;
    }
  }, [oldestId]);

  function loadOlder() {
    const list = listRef.current;
    if (list) fromBottom.current = list.scrollHeight - list.scrollTop;
    onLoadOlder();
  }

  return (
    <div ref={listRef} className={styles.list} role="log" aria-label="Mesaje" tabIndex={0}>
      <div className={styles.inner}>
        {hasOlder && (
          <div className={styles.older}>
            <Button variant="text" size="sm" loading={loadingOlder} onClick={loadOlder}>
              Mesaje mai vechi
            </Button>
          </div>
        )}

        {messages.length === 0 && !pendingBody && !readOnly && (
          <p className={styles.empty}>
            Scrie primul mesaj. Poți întreba despre disponibilitate, vizionare sau contract.
          </p>
        )}

        {messages.map((message, index) => {
          const day = formatDayLabel(message.createdAt);
          const newDay = index === 0 || formatDayLabel(messages[index - 1].createdAt) !== day;
          return (
            <Fragment key={message.id}>
              {newDay && <span className={styles.day}>{day}</span>}
              <MessageBubble
                body={message.body}
                mine={message.senderId === currentUserId}
                createdAt={message.createdAt}
                read={message.read}
              />
            </Fragment>
          );
        })}

        {pendingBody && <MessageBubble body={pendingBody} mine />}
      </div>
    </div>
  );
}
