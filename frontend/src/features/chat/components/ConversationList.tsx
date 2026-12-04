"use client";

import { useState } from "react";
import { useAuth } from "@/features/auth/context/AuthContext";
import { getApiErrorMessage } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { Icon } from "@/shared/components/Icon";
import { LinkButton } from "@/shared/components/LinkButton";
import { Spinner } from "@/shared/components/Spinner";
import { useConversations } from "../hooks/useConversations";
import { usePresence } from "../realtime/usePresence";
import { ConversationListItem } from "./ConversationListItem";
import styles from "./ConversationList.module.css";

export interface ConversationListProps {
  activeId?: number;
}

export function ConversationList({ activeId }: ConversationListProps) {
  const query = useConversations();
  const { user } = useAuth();
  const [search, setSearch] = useState("");
  const online = usePresence(
    query.data?.pages.flatMap((page) => page.items.map((item) => item.otherParticipant.id)) ?? [],
  );

  if (query.isPending) {
    return (
      <div className={styles.state}>
        <Spinner />
      </div>
    );
  }

  if (!query.data) {
    return (
      <div className={styles.state}>
        <p>{getApiErrorMessage(query.error, "Nu am putut încărca conversațiile.")}</p>
        <Button size="sm" onClick={() => query.refetch()}>
          Încearcă din nou
        </Button>
      </div>
    );
  }

  const conversations = query.data.pages.flatMap((page) => page.items);

  if (conversations.length === 0) {
    const isLandlord = user?.role === "LANDLORD";
    return (
      <div className={styles.state}>
        <span className={styles.emptyIcon}>
          <Icon name="message" size={28} />
        </span>
        <h2 className={styles.emptyTitle}>Nu ai niciun mesaj încă</h2>
        <p>
          {isLandlord
            ? "Apasă „Contactează chiriașul” pe pagina unei cereri ca să începi o conversație."
            : "Apasă „Contactează proprietarul” pe pagina unui anunț ca să începi o conversație."}
        </p>
        <LinkButton href={isLandlord ? "/requests" : "/listings"}>
          {isLandlord ? "Vezi cererile" : "Caută anunțuri"}
        </LinkButton>
      </div>
    );
  }

  // Filtrează doar conversațiile deja încărcate; API-ul nu are căutare.
  const term = search.trim().toLocaleLowerCase("ro");
  const visible = conversations.filter(({ otherParticipant, target, lastMessage }) =>
    [otherParticipant.displayName, target.title, lastMessage?.body ?? ""].some((text) =>
      text.toLocaleLowerCase("ro").includes(term),
    ),
  );

  return (
    <div className={styles.list}>
      <label className={styles.search}>
        <Icon name="search" />
        <input
          type="search"
          className={styles.input}
          placeholder="Caută în conversații"
          aria-label="Caută în conversații"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
      </label>

      <div className={styles.scroll}>
        {visible.length === 0 ? (
          <p className={styles.noResults}>Nicio conversație nu se potrivește.</p>
        ) : (
          <ul className={styles.items}>
            {visible.map((conversation) => (
              <ConversationListItem
                key={conversation.id}
                conversation={conversation}
                active={conversation.id === activeId}
                online={online.has(conversation.otherParticipant.id)}
              />
            ))}
          </ul>
        )}

        {query.hasNextPage && (
          <div className={styles.more}>
            <Button
              variant="text"
              size="sm"
              loading={query.isFetchingNextPage}
              onClick={() => query.fetchNextPage()}
            >
              Mai multe conversații
            </Button>
          </div>
        )}
      </div>
    </div>
  );
}
