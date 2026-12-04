"use client";

import { useEffect, useRef, useState } from "react";
import Link from "next/link";
import { useAuth } from "@/features/auth/context/AuthContext";
import { Avatar } from "@/shared/components/Avatar";
import { ConfirmDialog } from "@/shared/components/ConfirmDialog";
import { Icon } from "@/shared/components/Icon";
import { useBlockUser } from "../hooks/useBlockUser";
import { useHideConversation } from "../hooks/useHideConversation";
import { usePresence } from "../realtime/usePresence";
import { useChatSocket } from "../realtime/useChatSocket";
import type { Conversation, ConversationTarget } from "../types";
import { splitDisplayName } from "../utils/formatters";
import { OnlineDot } from "./OnlineDot";
import { TypingIndicator } from "./TypingIndicator";
import styles from "./ConversationHeader.module.css";

export interface ConversationHeaderProps {
  conversation: Conversation;
}

/** Pagina anunțului sau a cererii; chiriașul își vede cererile în „Cererile mele”. */
function targetHref(target: ConversationTarget, isTenant: boolean): string {
  if (target.type === "LISTING") return `/listings/${target.id}`;
  return isTenant ? "/my-requests" : `/requests/${target.id}`;
}

export function ConversationHeader({ conversation }: ConversationHeaderProps) {
  const { id, otherParticipant, target, readOnly, readOnlyReason } = conversation;
  const { user } = useAuth();
  const hide = useHideConversation();
  const block = useBlockUser(id);
  const online = usePresence([otherParticipant.id]).has(otherParticipant.id);
  const typing = useChatSocket().typingIn.has(id);
  const [menuOpen, setMenuOpen] = useState(false);
  const [confirmBlock, setConfirmBlock] = useState(false);
  const menuRef = useRef<HTMLDivElement>(null);

  const blocked = readOnlyReason === "BLOCKED_BY_ME";
  const deleted = readOnlyReason === "USER_DELETED";

  useEffect(() => {
    if (!menuOpen) return;

    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === "Escape") setMenuOpen(false);
    };
    const onPointerDown = (event: PointerEvent) => {
      if (!menuRef.current?.contains(event.target as Node)) setMenuOpen(false);
    };

    window.addEventListener("keydown", onKeyDown);
    window.addEventListener("pointerdown", onPointerDown);
    return () => {
      window.removeEventListener("keydown", onKeyDown);
      window.removeEventListener("pointerdown", onPointerDown);
    };
  }, [menuOpen]);

  return (
    <div className={styles.wrapper}>
      <header className={styles.header}>
        <Link href="/messages" className={styles.back} aria-label="Înapoi la mesaje">
          <Icon name="chevron-left" size={24} />
        </Link>

        <span className={styles.avatar}>
          <Avatar
            {...splitDisplayName(otherParticipant.displayName)}
            avatarUrl={otherParticipant.avatar}
            size="md"
          />
          {online && <OnlineDot />}
        </span>

        <div className={styles.info}>
          <h2 className={styles.name}>{otherParticipant.displayName}</h2>
          {typing ? (
            <TypingIndicator name={otherParticipant.displayName} />
          ) : target.active ? (
            <Link className={styles.target} href={targetHref(target, user?.role === "TENANT")}>
              {target.title}
            </Link>
          ) : (
            <p className={styles.inactiveTarget}>{target.title}</p>
          )}
        </div>

        <div className={styles.menuArea} ref={menuRef}>
          <button
            type="button"
            className={styles.menuButton}
            aria-label="Opțiunile conversației"
            aria-expanded={menuOpen}
            onClick={() => setMenuOpen(!menuOpen)}
          >
            <Icon name="more" size={22} />
          </button>

          {menuOpen && (
            <div className={styles.menu}>
              <button
                type="button"
                className={styles.menuItem}
                disabled={hide.isPending}
                onClick={() => {
                  setMenuOpen(false);
                  hide.mutate(id);
                }}
              >
                <Icon name="eye-off" /> Ascunde conversația
              </button>
              {!deleted && (
                <button
                  type="button"
                  className={`${styles.menuItem} ${blocked ? "" : styles.danger}`}
                  disabled={block.isPending}
                  onClick={() => {
                    setMenuOpen(false);
                    if (blocked) block.mutate(false);
                    else setConfirmBlock(true);
                  }}
                >
                  <Icon name="ban" />
                  {blocked ? "Deblochează utilizatorul" : "Blochează utilizatorul"}
                </button>
              )}
            </div>
          )}
        </div>
      </header>

      {!target.active && (
        <p className={styles.note}>
          <Icon name="alert" />
          <span>
            <strong>
              {target.type === "LISTING"
                ? "Acest anunț nu mai este activ."
                : "Această cerere nu mai este activă."}
            </strong>{" "}
            {readOnly
              ? "Poți citi conversația, dar nu mai poți trimite mesaje noi."
              : "Conversația rămâne disponibilă."}
          </span>
        </p>
      )}

      <ConfirmDialog
        open={confirmBlock}
        title={`Blochezi pe ${otherParticipant.displayName}?`}
        message="Nu veți mai putea să vă scrieți. Utilizatorul nu află că l-ai blocat. Poți debloca oricând din această conversație."
        confirmLabel="Blochează"
        tone="danger"
        loading={block.isPending}
        onCancel={() => setConfirmBlock(false)}
        onConfirm={() => block.mutate(true, { onSettled: () => setConfirmBlock(false) })}
      />
    </div>
  );
}
