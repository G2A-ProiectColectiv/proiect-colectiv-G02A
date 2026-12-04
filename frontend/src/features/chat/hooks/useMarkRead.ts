"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { markRead } from "../api/chatApi";
import { chatKeys } from "./chatKeys";

export function useMarkRead() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (conversationId: number) => markRead(conversationId),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: chatKeys.unread() });
      void queryClient.invalidateQueries({ queryKey: chatKeys.conversations() });
    },
  });
}
