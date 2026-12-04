export const chatKeys = {
  all: ["chat"] as const,
  conversations: () => [...chatKeys.all, "conversations"] as const,
  conversation: (id: number) => [...chatKeys.all, "conversation", id] as const,
  messages: (id: number) => [...chatKeys.all, "messages", id] as const,
  allPresence: () => [...chatKeys.all, "presence"] as const,
  presence: (userIds: number[]) => [...chatKeys.allPresence(), userIds] as const,
  unread: () => [...chatKeys.all, "unread"] as const,
};

/** Interogarea periodică: rezervă când socketul nu merge și pentru „Citit”, care nu vine pe socket. */
export const CHAT_REFETCH_MS = 30_000;
