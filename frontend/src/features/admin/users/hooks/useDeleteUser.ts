"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { deleteUser } from "../api/adminUsersApi";
import { adminUserKeys } from "./adminUserKeys";

export function useDeleteUser() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => deleteUser(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: adminUserKeys.all }),
  });
}
