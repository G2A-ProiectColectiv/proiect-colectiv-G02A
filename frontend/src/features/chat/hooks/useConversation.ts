"use client";

import { useQuery } from "@tanstack/react-query";
import { getConversation } from "../api/chatApi";
import { CHAT_REFETCH_MS, chatKeys } from "./chatKeys";

export function useConversation(id: number) {
  return useQuery({
    queryKey: chatKeys.conversation(id),
    queryFn: () => getConversation(id),
    enabled: Number.isInteger(id) && id > 0,
    refetchInterval: CHAT_REFETCH_MS,
    retry: false,
  });
}
