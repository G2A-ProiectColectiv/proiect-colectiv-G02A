export const chatKeys = {
  all: ["chat"] as const,
  conversations: () => [...chatKeys.all, "conversations"] as const,
  conversation: (id: number) => [...chatKeys.all, "conversation", id] as const,
  messages: (id: number) => [...chatKeys.all, "messages", id] as const,
  unread: () => [...chatKeys.all, "unread"] as const,
};

/** Până la timpul real (etapa 2.8) datele se reîmprospătează prin interogare periodică. */
export const CHAT_REFETCH_MS = 30_000;
