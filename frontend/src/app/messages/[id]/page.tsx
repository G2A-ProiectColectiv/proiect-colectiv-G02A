import { Suspense } from "react";
import type { Metadata } from "next";
import { MessagesView } from "@/features/chat/views/MessagesView";
import { Spinner } from "@/shared/components/Spinner";
import styles from "./page.module.css";

export const metadata: Metadata = { title: "Conversație" };

type ConversationParams = PageProps<"/messages/[id]">["params"];

/* Cu `cacheComponents`, parametrii din URL se citesc într-un `Suspense`. */
async function ConversationRoute({ params }: { params: ConversationParams }) {
  const { id } = await params;
  return <MessagesView conversationId={Number(id)} />;
}

export default function ConversationPage({ params }: PageProps<"/messages/[id]">) {
  return (
    <div className={styles.page}>
      <Suspense fallback={<Spinner size="lg" />}>
        <ConversationRoute params={params} />
      </Suspense>
    </div>
  );
}
