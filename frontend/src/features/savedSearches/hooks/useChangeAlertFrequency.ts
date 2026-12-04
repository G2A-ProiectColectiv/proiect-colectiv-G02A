"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { getApiErrorMessage } from "@/shared/api/apiError";
import { toast } from "@/shared/components/Toaster";
import { changeAlertFrequency } from "../api/savedSearchesApi";
import type { AlertFrequency } from "../types";
import { savedSearchKeys } from "./savedSearchKeys";

export function useChangeAlertFrequency(id: number) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (frequency: AlertFrequency) => changeAlertFrequency(id, frequency),
    onSuccess: () => toast.success("Frecvența alertelor a fost schimbată."),
    onError: (error) => toast.error(getApiErrorMessage(error)),
    onSettled: () => queryClient.invalidateQueries({ queryKey: savedSearchKeys.all }),
  });
}
