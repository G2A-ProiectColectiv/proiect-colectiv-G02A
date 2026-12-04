import type { Metadata } from "next";
import { MessagesView } from "@/features/chat/views/MessagesView";
import styles from "./page.module.css";

export const metadata: Metadata = { title: "Mesaje" };

export default function MessagesPage() {
  return (
    <div className={styles.page}>
      <MessagesView />
    </div>
  );
}
