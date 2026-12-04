import { httpClient } from "@/shared/api/httpClient";
import type { PageResponse } from "@/shared/types/api";
import type {
  Conversation,
  ConversationSummary,
  Message,
  MessagePage,
  Presence,
  StartConversationRequest,
  UnreadCount,
} from "../types";

/** `201` pentru o conversație nouă, `200` pentru cea existentă; corpul e același. */
export async function startConversation(request: StartConversationRequest): Promise<Conversation> {
  const { data } = await httpClient.post<Conversation>("/conversations", request);
  return data;
}

export async function getConversations(
  page: number,
  size = 20,
): Promise<PageResponse<ConversationSummary>> {
  const { data } = await httpClient.get<PageResponse<ConversationSummary>>("/conversations", {
    params: { page, size },
  });
  return data;
}

export async function getConversation(id: number): Promise<Conversation> {
  const { data } = await httpClient.get<Conversation>(`/conversations/${id}`);
  return data;
}

export async function hideConversation(id: number): Promise<void> {
  await httpClient.post(`/conversations/${id}/hide`);
}

export async function blockConversation(id: number): Promise<void> {
  await httpClient.post(`/conversations/${id}/block`);
}

export async function unblockConversation(id: number): Promise<void> {
  await httpClient.post(`/conversations/${id}/unblock`);
}

/** Istoric cu cursor: `before` este id-ul celui mai vechi mesaj deja încărcat. */
export async function getMessages(
  conversationId: number,
  before: number | null,
  size = 30,
): Promise<MessagePage> {
  const { data } = await httpClient.get<MessagePage>(`/conversations/${conversationId}/messages`, {
    params: { before: before ?? undefined, size },
  });
  return data;
}

export async function sendMessage(conversationId: number, body: string): Promise<Message> {
  const url = `/conversations/${conversationId}/messages`;
  const { data } = await httpClient.post<Message>(url, { body });
  return data;
}

export async function markRead(conversationId: number): Promise<void> {
  await httpClient.post(`/conversations/${conversationId}/read`);
}

export async function getUnreadCount(): Promise<UnreadCount> {
  const { data } = await httpClient.get<UnreadCount>("/chat/unread-count");
  return data;
}

export async function getPresence(userIds: number[]): Promise<Presence[]> {
  const { data } = await httpClient.get<Presence[]>("/chat/presence", {
    params: { userIds: userIds.join(",") },
  });
  return data;
}
