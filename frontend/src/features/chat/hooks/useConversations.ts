"use client";

import { useInfiniteQuery } from "@tanstack/react-query";
import { getConversations } from "../api/chatApi";
import { CHAT_REFETCH_MS, chatKeys } from "./chatKeys";

export function useConversations() {
  return useInfiniteQuery({
    queryKey: chatKeys.conversations(),
    queryFn: ({ pageParam }) => getConversations(pageParam),
    initialPageParam: 0,
    getNextPageParam: (last) => (last.page + 1 < last.totalPages ? last.page + 1 : undefined),
    refetchInterval: CHAT_REFETCH_MS,
  });
}
