"use client";

import { useQuery } from "@tanstack/react-query";
import { getPresence } from "../api/chatApi";
import { chatKeys } from "../hooks/chatKeys";
import { useChatSocket } from "./useChatSocket";

/** Limita endpoint-ului. */
const MAX_IDS = 50;

/**
 * Cine e online dintre partenerii dați. Starea inițială vine din REST, schimbările din
 * socket (`ChatRealtimeProvider`). Fără conexiune nu arătăm pe nimeni online.
 */
export function usePresence(userIds: number[]): ReadonlySet<number> {
  const { connected } = useChatSocket();
  const ids = [...new Set(userIds)].sort((a, b) => a - b).slice(0, MAX_IDS);

  const query = useQuery({
    queryKey: chatKeys.presence(ids),
    queryFn: () => getPresence(ids),
    enabled: connected && ids.length > 0,
    retry: false,
  });

  if (!connected) return new Set();
  return new Set(query.data?.filter((item) => item.online).map((item) => item.userId));
}
