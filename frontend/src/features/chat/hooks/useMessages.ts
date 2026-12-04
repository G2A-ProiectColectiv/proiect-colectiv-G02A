"use client";

import { useInfiniteQuery } from "@tanstack/react-query";
import { getMessages } from "../api/chatApi";
import { CHAT_REFETCH_MS, chatKeys } from "./chatKeys";

/** Istoricul, cu cele mai noi mesaje primele; paginile următoare sunt mai vechi (CHAT-09). */
export function useMessages(conversationId: number) {
  return useInfiniteQuery({
    queryKey: chatKeys.messages(conversationId),
    queryFn: ({ pageParam }) => getMessages(conversationId, pageParam),
    initialPageParam: null as number | null,
    getNextPageParam: (last) => last.nextCursor ?? undefined,
    enabled: Number.isInteger(conversationId) && conversationId > 0,
    refetchInterval: CHAT_REFETCH_MS,
    retry: false,
  });
}
