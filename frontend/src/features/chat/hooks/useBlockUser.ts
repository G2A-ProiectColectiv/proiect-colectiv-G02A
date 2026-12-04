"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { getApiErrorMessage } from "@/shared/api/apiError";
import { toast } from "@/shared/components/Toaster";
import { blockConversation, unblockConversation } from "../api/chatApi";
import { chatKeys } from "./chatKeys";

/** Blochează sau deblochează celălalt participant din conversație (CHAT-13). */
export function useBlockUser(conversationId: number) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (block: boolean) =>
      block ? blockConversation(conversationId) : unblockConversation(conversationId),
    onSuccess: (_, block) => {
      toast.success(block ? "Utilizatorul a fost blocat." : "Utilizatorul a fost deblocat.");
      void queryClient.invalidateQueries({ queryKey: chatKeys.conversation(conversationId) });
    },
    onError: (error) => toast.error(getApiErrorMessage(error)),
  });
}
