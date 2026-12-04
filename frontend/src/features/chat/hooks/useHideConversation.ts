"use client";

import { useRouter } from "next/navigation";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { getApiErrorMessage } from "@/shared/api/apiError";
import { toast } from "@/shared/components/Toaster";
import { hideConversation } from "../api/chatApi";
import { chatKeys } from "./chatKeys";

/** Ascunde conversația doar din lista utilizatorului curent (CHAT-14). */
export function useHideConversation() {
  const router = useRouter();
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (conversationId: number) => hideConversation(conversationId),
    onSuccess: () => {
      toast.success("Conversația a fost ascunsă.");
      void queryClient.invalidateQueries({ queryKey: chatKeys.conversations() });
      void queryClient.invalidateQueries({ queryKey: chatKeys.unread() });
      router.push("/messages");
    },
    onError: (error) =>
      toast.error(getApiErrorMessage(error, "Conversația nu a putut fi ascunsă.")),
  });
}
