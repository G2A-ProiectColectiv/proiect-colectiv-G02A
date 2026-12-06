"use client";

import { useEffect, useId, useRef, useState } from "react";

import { Button } from "@/shared/components/Button";
import { FormField } from "@/shared/components/FormField";
import { Select } from "@/shared/components/Select";
import { toast } from "@/shared/components/Toaster";

import { getApiErrorMessage } from "@/shared/api/apiError";

import type { ReportTargetType } from "@/features/reports/types";
import type { CloseReportStatus } from "../types";

import { useCloseReports } from "../hooks/useCloseReports";

import styles from "./CloseReportDialog.module.css";

interface CloseReportDialogProps {
  open: boolean;
  targetType: ReportTargetType;
  targetId: number;
  onClose: () => void;
}

// Afiseaza dialogul pentru inchiderea rapoartelor.
export function CloseReportDialog({
                                    open,
                                    targetType,
                                    targetId,
                                    onClose,
                                  }: CloseReportDialogProps) {
  const dialogRef = useRef<HTMLDialogElement>(null);

  const titleId = useId();
  const statusId = useId();
  const noteId = useId();

  const [status, setStatus] =
    useState<CloseReportStatus | "">("");

  const [adminNote, setAdminNote] = useState("");
  const [statusError, setStatusError] = useState("");

  const mutation = useCloseReports();

  // Sincronizeaza starea dialogului cu proprietatea open.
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

  // Reseteaza valorile formularului.
  function resetForm() {
    setStatus("");
    setAdminNote("");
    setStatusError("");
    mutation.reset();
  }

  // Inchide dialogul daca nu exista o operatie in curs.
  function closeDialog() {
    if (mutation.isPending) return;

    resetForm();
    onClose();
  }

  // Trimite decizia administratorului catre backend.
  function handleSubmit(
    event: React.FormEvent<HTMLFormElement>
  ) {
    event.preventDefault();

    if (mutation.isPending) return;

    if (!status) {
      setStatusError("Selectează un status.");
      return;
    }

    setStatusError("");

    mutation.mutate(
      {
        targetType,
        targetId,
        request: {
          status,
          adminNote: adminNote.trim() || null,
        },
      },
      {
        onSuccess: () => {
          toast.success(
            "Rapoartele au fost închise cu succes."
          );

          resetForm();
          onClose();
        },
      }
    );
  }

  return (
    <dialog
      ref={dialogRef}
      className={styles.dialog}
      aria-labelledby={titleId}
      onCancel={(event) => {
        event.preventDefault();
        closeDialog();
      }}
      onClick={(event) => {
        if (event.target === dialogRef.current) {
          closeDialog();
        }
      }}
    >
      {open && (
        <form
          className={styles.body}
          onSubmit={handleSubmit}
          noValidate
        >
          <h2 id={titleId} className={styles.title}>
            Închide rapoartele
          </h2>

          <p className={styles.message}>
            Selectează rezultatul pentru rapoartele
            deschise asociate acestui element.
          </p>

          <FormField
            label="Status"
            htmlFor={statusId}
            required
            error={statusError || undefined}
          >
            <Select
              id={statusId}
              value={status}
              invalid={!!statusError}
              disabled={mutation.isPending}
              aria-required="true"
              aria-describedby={
                statusError
                  ? `${statusId}-error`
                  : undefined
              }
              onChange={(event) => {
                setStatus(
                  event.target.value as
                    | CloseReportStatus
                    | ""
                );

                setStatusError("");
              }}
            >
              <option value="" disabled>
                Alege un status
              </option>

              <option value="RESOLVED">
                Rezolvat
              </option>

              <option value="REJECTED">
                Respins
              </option>
            </Select>
          </FormField>

          <FormField
            label="Notă administrativă (opțional)"
            htmlFor={noteId}
          >
            <textarea
              id={noteId}
              rows={4}
              value={adminNote}
              disabled={mutation.isPending}
              placeholder="Adaugă o explicație pentru decizia luată..."
              className={styles.textarea}
              onChange={(event) =>
                setAdminNote(event.target.value)
              }
            />
          </FormField>

          <p className={styles.notice}>
            Această acțiune nu blochează și nu șterge
            automat elementul raportat.
          </p>

          {mutation.isError && (
            <p className={styles.error} role="alert">
              {getApiErrorMessage(
                mutation.error,
                "Rapoartele nu au putut fi închise."
              )}
            </p>
          )}

          <div className={styles.actions}>
            <Button
              type="button"
              variant="secondary"
              disabled={mutation.isPending}
              onClick={closeDialog}
            >
              Anulează
            </Button>

            <Button
              type="submit"
              loading={mutation.isPending}
            >
              Confirmă
            </Button>
          </div>
        </form>
      )}
    </dialog>
  );
}
