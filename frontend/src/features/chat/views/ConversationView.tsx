"use client";

import { useEffect } from "react";
import { useAuth } from "@/features/auth/context/AuthContext";
import { getApiErrorMessage, getApiErrorStatus } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { EmptyState } from "@/shared/components/EmptyState";
import { Icon } from "@/shared/components/Icon";
import { LinkButton } from "@/shared/components/LinkButton";
import { Spinner } from "@/shared/components/Spinner";
import { ConnectionNotice } from "../components/ConnectionNotice";
import { ConversationHeader } from "../components/ConversationHeader";
import { MessageComposer } from "../components/MessageComposer";
import { MessageList } from "../components/MessageList";
import { ReadOnlyNotice } from "../components/ReadOnlyNotice";
import { useBlockUser } from "../hooks/useBlockUser";
import { useConversation } from "../hooks/useConversation";
import { useMarkRead } from "../hooks/useMarkRead";
import { useMessages } from "../hooks/useMessages";
import { useSendMessage } from "../hooks/useSendMessage";
import { useChatSocket } from "../realtime/useChatSocket";
import { useTyping } from "../realtime/useTyping";
import styles from "./ConversationView.module.css";

export interface ConversationViewProps {
  conversationId: number;
}

export function ConversationView({ conversationId }: ConversationViewProps) {
  const { user } = useAuth();
  const conversation = useConversation(conversationId);
  const history = useMessages(conversationId);
  const send = useSendMessage(conversationId);
  const block = useBlockUser(conversationId);
  const { mutate: markRead } = useMarkRead();
  const { interrupted } = useChatSocket();
  const { notifyTyping, stopTyping } = useTyping(conversationId);

  // Fără duplicate (paginile se pot suprapune la reîncărcare), de la vechi la nou.
  const fetched = history.data?.pages.flatMap((page) => page.messages) ?? [];
  const messages = [...new Map(fetched.map((message) => [message.id, message])).values()].sort(
    (a, b) => a.id - b.id,
  );

  // La deschidere și la fiecare mesaj primit, conversația se marchează ca citită (CHAT-10).
  const loaded = history.isSuccess;
  const newestReceivedId = messages.findLast((message) => message.senderId !== user?.id)?.id;
  useEffect(() => {
    if (loaded) markRead(conversationId);
  }, [loaded, newestReceivedId, conversationId, markRead]);

  const validId = Number.isInteger(conversationId) && conversationId > 0;

  if (!validId || getApiErrorStatus(conversation.error) === 404) {
    return (
      <div className={styles.state}>
        <EmptyState
          title="Conversația nu a fost găsită"
          icon={<Icon name="alert" size={26} />}
          action={<LinkButton href="/messages">Înapoi la mesaje</LinkButton>}
        />
      </div>
    );
  }

  if (!user || conversation.isPending || history.isPending) {
    return (
      <div className={styles.state}>
        <Spinner size="lg" />
      </div>
    );
  }

  // La o reîncărcare periodică eșuată păstrăm ce era deja pe ecran.
  if (!conversation.data || !history.data) {
    return (
      <div className={styles.state}>
        <EmptyState
          title="Nu am putut încărca conversația"
          description={getApiErrorMessage(conversation.error ?? history.error)}
          icon={<Icon name="alert" size={26} />}
          action={
            <Button
              onClick={() => {
                void conversation.refetch();
                void history.refetch();
              }}
            >
              Încearcă din nou
            </Button>
          }
        />
      </div>
    );
  }

  const { readOnly, readOnlyReason } = conversation.data;

  return (
    <div className={styles.conversation}>
      <ConversationHeader conversation={conversation.data} />
      {interrupted && <ConnectionNotice />}
      <MessageList
        messages={messages}
        currentUserId={user.id}
        readOnly={readOnly}
        pendingBody={send.isPending ? send.variables : undefined}
        hasOlder={history.hasNextPage}
        loadingOlder={history.isFetchingNextPage}
        onLoadOlder={() => void history.fetchNextPage()}
      />
      {readOnly ? (
        <ReadOnlyNotice
          reason={readOnlyReason}
          unblocking={block.isPending}
          onUnblock={() => block.mutate(false)}
        />
      ) : (
        <MessageComposer
          sending={send.isPending}
          rateLimited={getApiErrorStatus(send.error) === 429}
          onTyping={notifyTyping}
          onStopTyping={stopTyping}
          onSend={(body, onSent) => send.mutate(body, { onSuccess: onSent })}
        />
      )}
    </div>
  );
}
