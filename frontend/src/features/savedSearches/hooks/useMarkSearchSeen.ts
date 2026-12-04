"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { markSearchSeen } from "../api/savedSearchesApi";
import { savedSearchKeys } from "./savedSearchKeys";

/** La „Vezi rezultatele” numărul de anunțuri noi revine la zero (CAUT-14). */
export function useMarkSearchSeen() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => markSearchSeen(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: savedSearchKeys.all }),
  });
}
