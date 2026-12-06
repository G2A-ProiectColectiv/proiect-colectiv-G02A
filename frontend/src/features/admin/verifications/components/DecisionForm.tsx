"use client";

import { useId, useState, type FormEvent } from "react";

import { Button } from "@/shared/components/Button";
import { ConfirmDialog } from "@/shared/components/ConfirmDialog";
import { getApiErrorMessage } from "@/shared/api/apiError";

import type { RejectionReason } from "@/features/verification/types";

import { useApprove } from "../hooks/useApprove";
import { useReject } from "../hooks/useReject";
import type { AdminVerificationDetails } from "../types";

import styles from "./DecisionForm.module.css";

interface DecisionFormProps {
  verification: AdminVerificationDetails;
}

type Decision = "APPROVE" | "REJECT";

const REJECTION_REASONS: {
  value: RejectionReason;
  label: string;
}[] = [
  {
    value: "ILLEGIBLE",
    label: "Document ilizibil",
  },
  {
    value: "DIFFERENT_NAME",
    label: "Numele nu corespunde",
  },
  {
    value: "DIFFERENT_ADDRESS",
    label: "Adresa nu corespunde",
  },
  {
    value: "EXPIRED_DOCUMENT",
    label: "Document expirat",
  },
  {
    value: "OTHER",
    label: "Alt motiv",
  },
];

// Gestioneaza aprobarea si respingerea unei verificari.
export function DecisionForm({
                               verification,
                             }: DecisionFormProps) {
  const formId = useId();

  const [decision, setDecision] =
    useState<Decision>("APPROVE");

  const [cadastralNumber, setCadastralNumber] =
    useState(verification.cadastralNumber ?? "");

  const [reason, setReason] =
    useState<RejectionReason | "">("");

  const [comment, setComment] = useState("");

  const [error, setError] =
    useState<string | null>(null);

  const [confirmOpen, setConfirmOpen] =
    useState(false);

  const approveMutation = useApprove();
  const rejectMutation = useReject();

  const isPending =
    approveMutation.isPending ||
    rejectMutation.isPending;

  const isProperty =
    verification.type === "PROPERTY";

  // Valideaza datele necesare pentru decizia selectata.
  function validateDecision(): boolean {
    if (
      decision === "APPROVE" &&
      isProperty &&
      !cadastralNumber.trim()
    ) {
      setError("Introdu numărul cadastral.");
      return false;
    }

    if (decision === "REJECT" && !reason) {
      setError("Selectează motivul respingerii.");
      return false;
    }

    if (decision === "REJECT" && !comment.trim()) {
      setError("Introdu un comentariu pentru proprietar.");
      return false;
    }

    setError(null);
    return true;
  }

  // Deschide confirmarea dupa validarea formularului.
  function handleSubmit(
    event: FormEvent<HTMLFormElement>
  ) {
    event.preventDefault();

    if (validateDecision()) {
      setConfirmOpen(true);
    }
  }

  // Trimite decizia administratorului catre backend.
  function handleConfirm() {
    if (
      isPending ||
      verification.status !== "PENDING" ||
      !validateDecision()
    ) {
      return;
    }

    setError(null);

    if (decision === "APPROVE") {
      approveMutation.mutate(
        {
          id: verification.id,
          request: isProperty
            ? {
              cadastralNumber: cadastralNumber.trim(),
            }
            : {},
        },
        {
          onSuccess: () => {
            setConfirmOpen(false);
            approveMutation.reset();
          },

          onError: (error) => {
            setConfirmOpen(false);

            setError(
              getApiErrorMessage(
                error,
                "Verificarea nu a putut fi aprobată.",
              ),
            );

            approveMutation.reset();
          },
        },
      );

      return;
    }

    if (!reason) return;

    rejectMutation.mutate(
      {
        id: verification.id,
        request: {
          reason,
          comment: comment.trim(),
        },
      },
      {
        onSuccess: () => {
          setConfirmOpen(false);
          rejectMutation.reset();
        },

        onError: (error) => {
          setConfirmOpen(false);

          setError(
            getApiErrorMessage(
              error,
              "Verificarea nu a putut fi respinsă.",
            ),
          );

          rejectMutation.reset();
        },
      },
    );
  }

  if (verification.status !== "PENDING") {
    return null;
  }

  return (
    <section className={styles.card}>
      <div className={styles.header}>
        <h2 className={styles.title}>
          Decizia administratorului
        </h2>

        <p className={styles.description}>
          Aprobă sau respinge cererea după verificarea
          documentelor și compararea informațiilor.
        </p>
      </div>

      <form
        className={styles.form}
        onSubmit={handleSubmit}
        noValidate
      >
        <fieldset
          className={styles.fields}
          disabled={isPending}
        >
          <legend className={styles.legend}>
            Selectează decizia
          </legend>

          <div className={styles.options}>
            <label className={styles.option}>
              <input
                type="radio"
                name={`${formId}-decision`}
                value="APPROVE"
                checked={decision === "APPROVE"}
                onChange={() => {
                  setDecision("APPROVE");
                  setError(null);
                }}
              />

              Aprobă verificarea
            </label>

            <label className={styles.option}>
              <input
                type="radio"
                name={`${formId}-decision`}
                value="REJECT"
                checked={decision === "REJECT"}
                onChange={() => {
                  setDecision("REJECT");
                  setError(null);
                }}
              />

              Respinge verificarea
            </label>
          </div>

          {decision === "APPROVE" && isProperty && (
            <div className={styles.field}>
              <label htmlFor={`${formId}-cadastral`}>
                Număr cadastral
              </label>

              <input
                id={`${formId}-cadastral`}
                type="text"
                className={styles.input}
                value={cadastralNumber}
                onChange={(event) =>
                  setCadastralNumber(event.target.value)
                }
                placeholder="Introdu numărul cadastral"
                autoComplete="off"
                required
              />

              <p className={styles.hint}>
                Introdu numărul cadastral din extrasul
                de carte funciară.
              </p>
            </div>
          )}

          {decision === "REJECT" && (
            <>
              <div className={styles.field}>
                <label htmlFor={`${formId}-reason`}>
                  Motivul respingerii
                </label>

                <select
                  id={`${formId}-reason`}
                  className={styles.input}
                  value={reason}
                  onChange={(event) =>
                    setReason(
                      event.target.value as
                        RejectionReason | "",
                    )
                  }
                  required
                >
                  <option value="">
                    Selectează motivul
                  </option>

                  {REJECTION_REASONS.map((item) => (
                    <option
                      key={item.value}
                      value={item.value}
                    >
                      {item.label}
                    </option>
                  ))}
                </select>
              </div>

              <div className={styles.field}>
                <label htmlFor={`${formId}-comment`}>
                  Comentariu pentru proprietar
                </label>

                <textarea
                  id={`${formId}-comment`}
                  className={styles.textarea}
                  value={comment}
                  onChange={(event) =>
                    setComment(event.target.value)
                  }
                  placeholder="Explică motivul respingerii..."
                  rows={4}
                  required
                />

                <p className={styles.hint}>
                  Nu include CNP-ul sau alte date
                  sensibile din documente.
                </p>
              </div>
            </>
          )}

          {error && (
            <p className={styles.error} role="alert">
              {error}
            </p>
          )}

          <Button
            type="submit"
            variant={
              decision === "APPROVE"
                ? "primary"
                : "danger"
            }
            loading={isPending}
            fullWidth
          >
            {decision === "APPROVE"
              ? "Aprobă verificarea"
              : "Respinge verificarea"}
          </Button>
        </fieldset>
      </form>

      <ConfirmDialog
        open={confirmOpen}
        title={
          decision === "APPROVE"
            ? "Aprobarea verificării"
            : "Respingerea verificării"
        }
        message="Confirmi această decizie? Proprietarul va fi informat, iar documentele vor fi supuse politicii de ștergere."
        confirmLabel="Confirmă decizia"
        tone={
          decision === "APPROVE"
            ? "primary"
            : "danger"
        }
        loading={isPending}
        onConfirm={handleConfirm}
        onCancel={() => setConfirmOpen(false)}
      />
    </section>
  );
}
