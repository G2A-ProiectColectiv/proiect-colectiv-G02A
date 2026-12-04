"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { getApiErrorMessage } from "@/shared/api/apiError";
import { toast } from "@/shared/components/Toaster";
import { deleteSavedSearch } from "../api/savedSearchesApi";
import { savedSearchKeys } from "./savedSearchKeys";

export function useDeleteSavedSearch() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => deleteSavedSearch(id),
    onSuccess: () => {
      toast.success("Căutarea a fost ștearsă.");
      void queryClient.invalidateQueries({ queryKey: savedSearchKeys.all });
    },
    onError: (error) => toast.error(getApiErrorMessage(error)),
  });
}
