"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { listingKeys } from "@/features/listings/hooks/listingKeys";
import type { DeleteContentRequest } from "@/shared/types/moderation";
import { deleteListing } from "../api/adminListingsApi";
import { adminListingKeys } from "./adminListingKeys";

export function useDeleteAdminListing() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, request }: { id: number; request: DeleteContentRequest }) =>
      deleteListing(id, request),
    onSuccess: () =>
      Promise.all([
        queryClient.invalidateQueries({ queryKey: adminListingKeys.all }),
        queryClient.invalidateQueries({ queryKey: listingKeys.all }),
      ]),
  });
}
