"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { getApiErrorMessage, getApiErrorStatus } from "@/shared/api/apiError";
import { toast } from "@/shared/components/Toaster";
import { selectTransport } from "../realtime/sendTransport";
import { chatKeys } from "./chatKeys";

export function useSendMessage(conversationId: number) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (body: string) => selectTransport().send(conversationId, body),
    // Așteptăm reîncărcarea istoricului, ca „se trimite...” să nu dispară înainte de mesajul real.
    onSuccess: async () => {
      void queryClient.invalidateQueries({ queryKey: chatKeys.conversations() });
      await queryClient.invalidateQueries({ queryKey: chatKeys.messages(conversationId) });
    },
    onError: (error) => {
      // 429 se afișează deasupra câmpului de scris.
      if (getApiErrorStatus(error) === 429) return;
      toast.error(getApiErrorMessage(error, "Mesajul nu a putut fi trimis."));
      void queryClient.invalidateQueries({ queryKey: chatKeys.conversation(conversationId) });
      // La o trimitere neconfirmată, istoricul arată dacă mesajul a ajuns totuși.
      void queryClient.invalidateQueries({ queryKey: chatKeys.messages(conversationId) });
    },
  });
}
