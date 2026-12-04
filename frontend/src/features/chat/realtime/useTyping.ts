"use client";

import { useCallback, useEffect, useRef } from "react";
import { publish } from "@/shared/realtime/stompClient";
import { useChatSocket } from "./useChatSocket";

/** Cel mult un semnal „scrie…” la două secunde. */
const THROTTLE_MS = 2000;
/** După atâta pauză considerăm că utilizatorul nu mai scrie. */
const IDLE_MS = 3000;

export function useTyping(conversationId: number) {
  const { typingIn } = useChatSocket();
  const lastSent = useRef(0);
  const idleTimer = useRef<ReturnType<typeof setTimeout>>(undefined);

  const stopTyping = useCallback(() => {
    clearTimeout(idleTimer.current);
    if (lastSent.current === 0) return;
    lastSent.current = 0;
    publish("/app/chat.typing", { conversationId, typing: false });
  }, [conversationId]);

  const notifyTyping = useCallback(() => {
    if (Date.now() - lastSent.current >= THROTTLE_MS) {
      if (publish("/app/chat.typing", { conversationId, typing: true })) {
        lastSent.current = Date.now();
      }
    }
    clearTimeout(idleTimer.current);
    idleTimer.current = setTimeout(stopTyping, IDLE_MS);
  }, [conversationId, stopTyping]);

  // La părăsirea conversației semnalul se oprește.
  useEffect(() => stopTyping, [stopTyping]);

  return { isTyping: typingIn.has(conversationId), notifyTyping, stopTyping };
}
