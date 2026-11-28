"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { listingKeys } from "@/features/listings/hooks/listingKeys";
import type { BlockContentRequest } from "@/shared/types/moderation";
import { blockListing } from "../api/adminListingsApi";
import { adminListingKeys } from "./adminListingKeys";

export function useBlockListing() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, request }: { id: number; request: BlockContentRequest }) =>
      blockListing(id, request),
    onSuccess: () =>
      Promise.all([
        queryClient.invalidateQueries({ queryKey: adminListingKeys.all }),
        // Un anunt blocat dispare din cautarea publica.
        queryClient.invalidateQueries({ queryKey: listingKeys.all }),
      ]),
  });
}
