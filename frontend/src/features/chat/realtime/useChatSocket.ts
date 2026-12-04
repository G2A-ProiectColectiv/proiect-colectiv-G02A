"use client";

import { createContext, useContext } from "react";
import { useConnectionStatus } from "@/shared/realtime/useConnectionStatus";

/** Conversațiile în care celălalt participant scrie acum. */
export const TypingContext = createContext<ReadonlySet<number>>(new Set());

export function useChatSocket() {
  const status = useConnectionStatus();
  const typingIn = useContext(TypingContext);

  return {
    connected: status === "connected",
    /** A existat o conexiune și s-a pierdut. */
    interrupted: status === "interrupted",
    typingIn,
  };
}
