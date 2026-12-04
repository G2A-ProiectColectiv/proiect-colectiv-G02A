"use client";

import { useEffect, useId, useRef, type ReactNode } from "react";
import { Icon } from "@/shared/components/Icon";
import styles from "./SearchDialog.module.css";

export interface SearchDialogProps {
  title: string;
  /** Cât se trimite formularul, dialogul nu se poate închide. */
  busy?: boolean;
  onClose: () => void;
  children: ReactNode;
}

/** Fereastra modală a formularelor de căutări salvate; se montează doar cât e deschisă. */
export function SearchDialog({ title, busy = false, onClose, children }: SearchDialogProps) {
  const ref = useRef<HTMLDialogElement>(null);
  const titleId = useId();

  useEffect(() => {
    const dialog = ref.current;
    if (dialog && !dialog.open) dialog.showModal();
  }, []);

  return (
    <dialog
      ref={ref}
      className={styles.dialog}
      aria-labelledby={titleId}
      onCancel={(event) => {
        event.preventDefault();
        if (!busy) onClose();
      }}
    >
      <div className={styles.body}>
        <header className={styles.header}>
          <h2 id={titleId} className={styles.title}>
            {title}
          </h2>
          <button
            type="button"
            className={styles.close}
            aria-label="Închide"
            disabled={busy}
            onClick={onClose}
          >
            <Icon name="x" />
          </button>
        </header>
        {children}
      </div>
    </dialog>
  );
}
