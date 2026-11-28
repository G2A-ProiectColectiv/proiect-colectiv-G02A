"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { requestKeys } from "@/features/rentalRequests/hooks/requestKeys";
import type { BlockContentRequest } from "@/shared/types/moderation";
import { blockRequest } from "../api/adminRequestsApi";
import { adminRequestKeys } from "./adminRequestKeys";

export function useBlockRequest() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, request }: { id: number; request: BlockContentRequest }) =>
      blockRequest(id, request),
    onSuccess: () =>
      Promise.all([
        queryClient.invalidateQueries({ queryKey: adminRequestKeys.all }),
        // O cerere blocata sau stearsa dispare din cautarea proprietarilor.
        queryClient.invalidateQueries({ queryKey: requestKeys.all }),
      ]),
  });
}
