import { Suspense } from "react";
import type { Metadata } from "next";
import { UnsubscribeView } from "@/features/alerts/views/UnsubscribeView";
import { Spinner } from "@/shared/components/Spinner";
import styles from "./page.module.css";

// Publică (nu apare în `proxy.ts`). Tokenul din URL nu se trimite mai departe prin Referer.
export const metadata: Metadata = { title: "Dezabonare de la alerte", referrer: "no-referrer" };

/* `useSearchParams` cere un `Suspense`. */
export default function UnsubscribePage() {
  return (
    <div className={styles.page}>
      <Suspense fallback={<Spinner size="lg" />}>
        <UnsubscribeView />
      </Suspense>
    </div>
  );
}
