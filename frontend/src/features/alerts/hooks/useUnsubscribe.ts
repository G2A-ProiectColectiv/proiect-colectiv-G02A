"use client";

import { useMutation, useQuery } from "@tanstack/react-query";
import { getApiErrorStatus } from "@/shared/api/apiError";
import { getUnsubscribePreview, unsubscribe } from "../api/unsubscribeApi";

/** `400` (token stricat sau expirat) și `404` (căutare ștearsă) înseamnă link nevalabil. */
function isDeadLink(error: unknown): boolean {
  const status = getApiErrorStatus(error);
  return status === 400 || status === 404;
}

export function useUnsubscribe(token: string) {
  const preview = useQuery({
    queryKey: ["unsubscribe", token],
    queryFn: () => getUnsubscribePreview(token),
    enabled: token !== "",
  });
  const confirm = useMutation({ mutationFn: () => unsubscribe(token) });

  return {
    preview,
    confirm,
    invalid: token === "" || isDeadLink(preview.error) || isDeadLink(confirm.error),
  };
}
