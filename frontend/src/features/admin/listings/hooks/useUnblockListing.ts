"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { listingKeys } from "@/features/listings/hooks/listingKeys";
import { unblockListing } from "../api/adminListingsApi";
import { adminListingKeys } from "./adminListingKeys";

export function useUnblockListing() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => unblockListing(id),
    onSuccess: () =>
      Promise.all([
        queryClient.invalidateQueries({ queryKey: adminListingKeys.all }),
        queryClient.invalidateQueries({ queryKey: listingKeys.all }),
      ]),
  });
}
