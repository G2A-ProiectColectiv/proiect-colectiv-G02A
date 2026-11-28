"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { requestKeys } from "@/features/rentalRequests/hooks/requestKeys";
import { unblockRequest } from "../api/adminRequestsApi";
import { adminRequestKeys } from "./adminRequestKeys";

export function useUnblockRequest() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => unblockRequest(id),
    onSuccess: () =>
      Promise.all([
        queryClient.invalidateQueries({ queryKey: adminRequestKeys.all }),
        // O cerere blocata sau stearsa dispare din cautarea proprietarilor.
        queryClient.invalidateQueries({ queryKey: requestKeys.all }),
      ]),
  });
}
