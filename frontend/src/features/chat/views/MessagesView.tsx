import { ConversationList } from "../components/ConversationList";
import { ConversationView } from "./ConversationView";
import styles from "./MessagesView.module.css";

export interface MessagesViewProps {
  /** Conversația deschisă; lipsește pe `/messages`. */
  conversationId?: number;
}

/** Pe desktop lista și firul stau alături; pe telefon se vede doar unul dintre ele. */
export function MessagesView({ conversationId }: MessagesViewProps) {
  const open = conversationId !== undefined;

  return (
    <main className={`${styles.page} ${open ? styles.open : ""}`}>
      <h1 className={styles.title}>Mesaje</h1>
      <div className={styles.panel}>
        <aside className={styles.list} aria-label="Conversații">
          <ConversationList activeId={conversationId} />
        </aside>
        <section className={styles.thread} aria-label="Conversația">
          {open ? (
            // `key`: textul început și erorile nu trec de la o conversație la alta.
            <ConversationView key={conversationId} conversationId={conversationId} />
          ) : (
            <p className={styles.placeholder}>Alege o conversație din listă.</p>
          )}
        </section>
      </div>
    </main>
  );
}
