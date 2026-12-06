"use client";

import {
  useEffect,
  useId,
  useRef,
  useState,
  type FormEvent,
} from "react";

import { Button } from "@/shared/components/Button";
import { getApiErrorMessage } from "@/shared/api/apiError";

import { useRevoke } from "../hooks/useRevoke";

import styles from "./RevokeDialog.module.css";

interface RevokeDialogProps {
  verificationId: number;
  open: boolean;
  onClose: () => void;
}

// Gestioneaza deschiderea si inchiderea dialogului.
export function RevokeDialog({
                               verificationId,
                               open,
                               onClose,
                             }: RevokeDialogProps) {
  const dialogRef = useRef<HTMLDialogElement>(null);
  const dialogId = useId();

  const revokeMutation = useRevoke();

  const isPending = revokeMutation.isPending;

  useEffect(() => {
    const dialog = dialogRef.current;

    if (!dialog) return;

    if (open && !dialog.open) {
      dialog.showModal();
    }

    if (!open && dialog.open) {
      dialog.close();
    }
  }, [open]);

  // Inchide dialogul doar daca nu exista o cerere in curs.
  function handleClose() {
    if (!isPending) {
      revokeMutation.reset();
      onClose();
    }
  }

  // Trimite solicitarea de revocare catre backend.
  function handleRevoke(
    comment: string,
    onError: (message: string) => void,
  ) {
    if (isPending) return;

    revokeMutation.mutate(
      {
        id: verificationId,
        request: {
          comment: comment.trim(),
        },
      },
      {
        onSuccess: () => {
          revokeMutation.reset();
          onClose();
        },

        onError: (error) => {
          onError(
            getApiErrorMessage(
              error,
              "Verificarea nu a putut fi retrasă.",
            ),
          );

          revokeMutation.reset();
        },
      },
    );
  }

  return (
    <dialog
      ref={dialogRef}
      className={styles.dialog}
      aria-labelledby={`${dialogId}-title`}
      aria-describedby={`${dialogId}-description`}
      onCancel={(event) => {
        event.preventDefault();
        handleClose();
      }}
      onClick={(event) => {
        if (event.target === dialogRef.current) {
          handleClose();
        }
      }}
    >
      {open && (
        <RevokeDialogBody
          key={verificationId}
          dialogId={dialogId}
          isPending={isPending}
          onConfirm={handleRevoke}
          onCancel={handleClose}
        />
      )}
    </dialog>
  );
}

interface RevokeDialogBodyProps {
  dialogId: string;
  isPending: boolean;
  onConfirm: (
    comment: string,
    onError: (message: string) => void,
  ) => void;
  onCancel: () => void;
}

// Afiseaza formularul pentru motivul retragerii.
function RevokeDialogBody({
                            dialogId,
                            isPending,
                            onConfirm,
                            onCancel,
                          }: RevokeDialogBodyProps) {
  const [comment, setComment] = useState("");

  const [error, setError] =
    useState<string | null>(null);

  // Valideaza motivul si confirma retragerea.
  function handleSubmit(
    event: FormEvent<HTMLFormElement>,
  ) {
    event.preventDefault();

    if (isPending) return;

    if (!comment.trim()) {
      setError("Introdu motivul retragerii.");
      return;
    }

    setError(null);
    onConfirm(comment, setError);
  }

  return (
    <form
      className={styles.body}
      onSubmit={handleSubmit}
      noValidate
    >
      <h2
        id={`${dialogId}-title`}
        className={styles.title}
      >
        Retragerea verificării
      </h2>

      <p
        id={`${dialogId}-description`}
        className={styles.description}
      >
        Verificarea aprobată anterior va fi retrasă.
        Introdu motivul acestei decizii.
      </p>

      <div className={styles.warning}>
        Proprietarul nu va mai beneficia de statutul
        verificat asociat acestei verificări.
      </div>

      <div className={styles.field}>
        <label htmlFor={`${dialogId}-comment`}>
          Motivul retragerii
        </label>

        <textarea
          id={`${dialogId}-comment`}
          className={styles.textarea}
          value={comment}
          onChange={(event) =>
            setComment(event.target.value)
          }
          placeholder="Explică motivul retragerii..."
          disabled={isPending}
          rows={4}
          required
        />

        <p className={styles.hint}>
          Nu include date personale sensibile.
        </p>
      </div>

      {error && (
        <p className={styles.error} role="alert">
          {error}
        </p>
      )}

      <div className={styles.actions}>
        <Button
          variant="secondary"
          disabled={isPending}
          onClick={onCancel}
        >
          Anulează
        </Button>

        <Button
          type="submit"
          variant="danger"
          loading={isPending}
        >
          Retrage verificarea
        </Button>
      </div>
    </form>
  );
}
