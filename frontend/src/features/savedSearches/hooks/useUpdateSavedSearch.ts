"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "@/shared/components/Toaster";
import { updateSavedSearch } from "../api/savedSearchesApi";
import type { SavedSearchRequest } from "../types";
import { savedSearchKeys } from "./savedSearchKeys";

export function useUpdateSavedSearch(id: number) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: SavedSearchRequest) => updateSavedSearch(id, request),
    onSuccess: () => {
      toast.success("Căutarea a fost actualizată.");
      void queryClient.invalidateQueries({ queryKey: savedSearchKeys.all });
    },
  });
}
