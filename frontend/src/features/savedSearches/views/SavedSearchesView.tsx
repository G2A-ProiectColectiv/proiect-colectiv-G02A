"use client";

import { getApiErrorMessage } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { EmptyState } from "@/shared/components/EmptyState";
import { Icon } from "@/shared/components/Icon";
import { LinkButton } from "@/shared/components/LinkButton";
import { Spinner } from "@/shared/components/Spinner";
import { SavedSearchList } from "../components/SavedSearchList";
import { useSavedSearches } from "../hooks/useSavedSearches";
import { MAX_SAVED_SEARCHES } from "../types";
import styles from "./SavedSearchesView.module.css";

export function SavedSearchesView() {
  const query = useSavedSearches();
  const count = query.data
    ? `${query.data.length} din maximum ${MAX_SAVED_SEARCHES} căutări salvate. `
    : "";

  return (
    <main className={styles.page}>
      <header className={styles.header}>
        <div>
          <h1 className={styles.title}>Căutările mele</h1>
          <p className={styles.subtitle}>{count}Alertele se trimit pe emailul contului.</p>
        </div>
        <LinkButton href="/listings">Caută și salvează</LinkButton>
      </header>

      {query.isPending && (
        <div className={styles.center}>
          <Spinner size="lg" />
        </div>
      )}

      {!query.data && query.isError && (
        <EmptyState
          title="Nu am putut încărca căutările"
          description={getApiErrorMessage(query.error)}
          icon={<Icon name="alert" size={26} />}
          action={<Button onClick={() => query.refetch()}>Încearcă din nou</Button>}
        />
      )}

      {query.data?.length === 0 && (
        <EmptyState
          title="Nu ai nicio căutare salvată"
          description="Caută locuințe, alege filtrele și apasă „Salvează căutarea”."
          icon={<Icon name="bookmark" size={26} />}
        />
      )}

      {query.data && query.data.length > 0 && <SavedSearchList searches={query.data} />}

      {query.data && query.data.length > 0 && (
        <p className={styles.note}>
          <Icon name="mail" />
          Fiecare email de alertă conține un link de dezabonare. Îl poți folosi fără să te
          autentifici.
        </p>
      )}
    </main>
  );
}
