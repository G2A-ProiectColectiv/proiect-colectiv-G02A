"use client";

import { useRouter } from "next/navigation";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { getApiErrorMessage } from "@/shared/api/apiError";
import { toast } from "@/shared/components/Toaster";
import { startConversation } from "../api/chatApi";
import type { StartConversationRequest } from "../types";
import { chatKeys } from "./chatKeys";

/** Pornește sau reia conversația (CHAT-03) și o deschide. */
export function useStartConversation() {
  const router = useRouter();
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: StartConversationRequest) => startConversation(request),
    onSuccess: (conversation) => {
      queryClient.setQueryData(chatKeys.conversation(conversation.id), conversation);
      void queryClient.invalidateQueries({ queryKey: chatKeys.conversations() });
      router.push(`/messages/${conversation.id}`);
    },
    onError: (error) =>
      toast.error(getApiErrorMessage(error, "Conversația nu a putut fi deschisă.")),
  });
}
