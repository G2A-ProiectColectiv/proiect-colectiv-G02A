"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { updateUser } from "../api/adminUsersApi";
import type { AdminUpdateUserRequest } from "../types";
import { adminUserKeys } from "./adminUserKeys";

export function useUpdateUser() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, request }: { id: number; request: AdminUpdateUserRequest }) =>
      updateUser(id, request),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: adminUserKeys.all }),
  });
}
