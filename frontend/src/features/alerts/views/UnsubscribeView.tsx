"use client";

import type { ReactNode } from "react";
import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { getApiErrorMessage } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { Icon, type IconName } from "@/shared/components/Icon";
import { LinkButton } from "@/shared/components/LinkButton";
import { Spinner } from "@/shared/components/Spinner";
import { useUnsubscribe } from "../hooks/useUnsubscribe";
import styles from "./UnsubscribeView.module.css";

const MANAGE_URL = "/saved-searches";

function StateCard({
  icon,
  title,
  warning = false,
  children,
}: {
  icon: IconName;
  title: string;
  warning?: boolean;
  children: ReactNode;
}) {
  return (
    <section className={styles.card} aria-live="polite">
      <span className={warning ? `${styles.icon} ${styles.warning}` : styles.icon}>
        <Icon name={icon} size={28} />
      </span>
      <h1 className={styles.title}>{title}</h1>
      {children}
    </section>
  );
}

/** Pagina din linkul „Dezabonează-mă” al emailului de alertă (ALERT-09). */
export function UnsubscribeView() {
  const token = useSearchParams().get("token") ?? "";
  const { preview, confirm, invalid } = useUnsubscribe(token);
  const name = <strong>„{preview.data?.searchName}”</strong>;

  function content() {
    if (invalid) {
      return (
        <StateCard icon="alert" title="Linkul nu mai este valabil" warning>
          <p className={styles.text}>
            Poate ai deschis un email vechi sau căutarea a fost deja ștearsă. Intră în cont ca
            să-ți gestionezi alertele.
          </p>
          {/* Fără sesiune, `proxy.ts` trimite la autentificare și apoi înapoi aici. */}
          <LinkButton href={MANAGE_URL}>Intră în cont</LinkButton>
        </StateCard>
      );
    }

    if (confirm.isSuccess) {
      return (
        <StateCard icon="check" title="Nu vei mai primi alerte">
          <p className={styles.text}>
            Pentru căutarea {name} nu îți mai trimitem emailuri. Dacă te-ai răzgândit, le poți
            porni din „Căutările mele”.
          </p>
          <Link href={MANAGE_URL} className={styles.outline}>
            Gestionează alertele
          </Link>
        </StateCard>
      );
    }

    if (preview.data) {
      return (
        <StateCard icon="bell-off" title="Nu mai vrei alerte?">
          <p className={styles.text}>
            Oprim emailurile pentru căutarea {name}. Căutarea rămâne salvată și poți porni
            alertele oricând.
          </p>
          {confirm.isError && (
            <p className={styles.error} role="alert">
              {getApiErrorMessage(confirm.error)}
            </p>
          )}
          <Button loading={confirm.isPending} onClick={() => confirm.mutate()}>
            Da, dezabonează-mă
          </Button>
          <Link href={MANAGE_URL} className={styles.manage}>
            Nu, gestionează alertele
          </Link>
        </StateCard>
      );
    }

    if (preview.isError) {
      return (
        <StateCard icon="alert" title="Nu am putut verifica linkul" warning>
          <p className={styles.text}>{getApiErrorMessage(preview.error)}</p>
          <Button onClick={() => preview.refetch()}>Încearcă din nou</Button>
        </StateCard>
      );
    }

    return <Spinner size="lg" />;
  }

  return <main className={styles.page}>{content()}</main>;
}
