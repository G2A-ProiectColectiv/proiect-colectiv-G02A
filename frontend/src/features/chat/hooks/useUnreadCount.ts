"use client";

import { useQuery } from "@tanstack/react-query";
import { useAuth } from "@/features/auth/context/AuthContext";
import { getUnreadCount } from "../api/chatApi";
import { CHAT_REFETCH_MS, chatKeys } from "./chatKeys";

/** Numărul total de mesaje necitite; doar chiriașii și proprietarii au chat (CHAT-18). */
export function useUnreadCount(): number {
  const { user } = useAuth();
  const enabled = user?.role === "TENANT" || user?.role === "LANDLORD";

  const query = useQuery({
    queryKey: chatKeys.unread(),
    queryFn: getUnreadCount,
    enabled,
    refetchInterval: CHAT_REFETCH_MS,
    retry: false,
  });

  return enabled ? (query.data?.count ?? 0) : 0;
}
