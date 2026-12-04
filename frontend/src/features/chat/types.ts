/* DTO-urile chatului (vezi `api-endpoints-faza-B.md`, secțiunile 1.3, 2 și 3). */

export type ConversationTargetType = "LISTING" | "REQUEST";

export interface Participant {
  id: number;
  /** Prenume și nume, sau „Utilizator șters”. */
  displayName: string;
  avatar: string | null;
  identityVerified: boolean;
}

export interface ConversationTarget {
  type: ConversationTargetType;
  id: number;
  title: string;
  active: boolean;
}

export interface Message {
  id: number;
  conversationId: number;
  senderId: number;
  body: string;
  createdAt: string;
  read: boolean;
}

export interface ConversationSummary {
  id: number;
  target: ConversationTarget;
  otherParticipant: Participant;
  lastMessage: Pick<Message, "body" | "senderId" | "createdAt"> | null;
  unreadCount: number;
  lastMessageAt: string | null;
}

export type ReadOnlyReason = "BLOCKED_BY_ME" | "USER_DELETED" | "TARGET_INACTIVE";

export interface Conversation {
  id: number;
  target: ConversationTarget;
  otherParticipant: Participant;
  readOnly: boolean;
  readOnlyReason: ReadOnlyReason | null;
}

/** Exact unul dintre cele două câmpuri. */
export type StartConversationRequest = { listingId: number } | { requestId: number };

export interface MessagePage {
  /** De la cel mai nou la cel mai vechi. */
  messages: Message[];
  nextCursor: number | null;
}

export interface UnreadCount {
  count: number;
}

/** `/user/queue/messages`. */
export interface RealtimeMessage {
  message: Message;
  conversation: { id: number; lastMessageAt: string };
}

/** `/user/queue/typing`. */
export interface TypingEvent {
  conversationId: number;
  userId: number;
  typing: boolean;
}

export interface Presence {
  userId: number;
  online: boolean;
}
