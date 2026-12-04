"use client";

import { useEffect, useState, type ReactNode } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useAuth } from "@/features/auth/context/AuthContext";
import { connectStomp, disconnectStomp } from "@/shared/realtime/stompClient";
import type { ApiError } from "@/shared/types/api";
import { chatKeys } from "../hooks/chatKeys";
import { appendMessage } from "../hooks/useMessages";
import type { Presence, RealtimeMessage, TypingEvent, UnreadCount } from "../types";
import { confirmSent, rejectAllSends, rejectSend } from "./sendTransport";
import { TypingContext } from "./useChatSocket";
import styles from "./ChatRealtimeProvider.module.css";

/** Dacă „a încetat să scrie” se pierde, indicatorul dispare singur. */
const TYPING_EXPIRES_MS = 5000;

/** Ține conexiunea de chat pentru chiriași și proprietari și pune ce primește în cache. */
export function ChatRealtimeProvider({ children }: { children: ReactNode }) {
  const { user } = useAuth();
  const queryClient = useQueryClient();
  const [typingIn, setTypingIn] = useState<ReadonlySet<number>>(new Set());

  const userId = user && user.role !== "ADMIN" ? user.id : null;

  useEffect(() => {
    if (userId === null) return;

    const timers = new Map<number, ReturnType<typeof setTimeout>>();

    function setTyping(conversationId: number, typing: boolean) {
      clearTimeout(timers.get(conversationId));
      if (typing) {
        timers.set(
          conversationId,
          setTimeout(() => setTyping(conversationId, false), TYPING_EXPIRES_MS),
        );
      }
      setTypingIn((current) => {
        if (current.has(conversationId) === typing) return current;
        const next = new Set(current);
        if (typing) next.add(conversationId);
        else next.delete(conversationId);
        return next;
      });
    }

    connectStomp(
      [
        {
          destination: "/user/queue/messages",
          onMessage: (payload) => {
            const { message } = payload as RealtimeMessage;
            appendMessage(queryClient, message);
            confirmSent(message);
            if (message.senderId !== userId) setTyping(message.conversationId, false);
            void queryClient.invalidateQueries({ queryKey: chatKeys.conversations() });
          },
        },
        {
          destination: "/user/queue/unread",
          onMessage: (payload) => {
            queryClient.setQueryData(chatKeys.unread(), payload as UnreadCount);
          },
        },
        {
          destination: "/user/queue/typing",
          onMessage: (payload) => {
            const event = payload as TypingEvent;
            if (event.userId !== userId) setTyping(event.conversationId, event.typing);
          },
        },
        {
          destination: "/user/queue/presence",
          onMessage: (payload) => {
            const change = payload as Presence;
            queryClient.setQueriesData<Presence[]>(
              { queryKey: chatKeys.allPresence() },
              (list) =>
                list && [...list.filter((item) => item.userId !== change.userId), change],
            );
          },
        },
        {
          destination: "/user/queue/errors",
          onMessage: (payload) => rejectSend(payload as ApiError),
        },
      ],
      // Ce s-a întâmplat cât am fost deconectați se reîncarcă.
      () => void queryClient.invalidateQueries({ queryKey: chatKeys.all }),
    );

    return () => {
      timers.forEach(clearTimeout);
      setTypingIn(new Set());
      rejectAllSends();
      disconnectStomp();
    };
  }, [userId, queryClient]);

  return (
    <TypingContext.Provider value={typingIn}>
      <div className={styles.root}>{children}</div>
    </TypingContext.Provider>
  );
}
