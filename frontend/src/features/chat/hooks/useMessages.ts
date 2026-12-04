"use client";

import { useInfiniteQuery, type InfiniteData, type QueryClient } from "@tanstack/react-query";
import { getMessages } from "../api/chatApi";
import type { Message, MessagePage } from "../types";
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

/** Pune în cache un mesaj primit pe socket, dacă istoricul conversației este deja încărcat. */
export function appendMessage(queryClient: QueryClient, message: Message): void {
  queryClient.setQueryData<InfiniteData<MessagePage, number | null>>(
    chatKeys.messages(message.conversationId),
    (data) => {
      if (!data) return data;
      const known = data.pages.some((page) => page.messages.some((item) => item.id === message.id));
      if (known) return data;
      const [first, ...rest] = data.pages;
      return { ...data, pages: [{ ...first, messages: [message, ...first.messages] }, ...rest] };
    },
  );
}
