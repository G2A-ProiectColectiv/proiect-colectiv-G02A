"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "@/shared/components/Toaster";
import { createSavedSearch } from "../api/savedSearchesApi";
import type { SavedSearchRequest } from "../types";
import { savedSearchKeys } from "./savedSearchKeys";

/** Erorile (inclusiv `409` la a 11-a căutare) le afișează dialogul. */
export function useCreateSavedSearch() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: SavedSearchRequest) => createSavedSearch(request),
    onSuccess: () => {
      toast.success("Căutarea a fost salvată.");
      void queryClient.invalidateQueries({ queryKey: savedSearchKeys.all });
    },
  });
}
