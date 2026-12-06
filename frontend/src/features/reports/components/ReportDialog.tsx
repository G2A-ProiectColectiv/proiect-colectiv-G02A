"use client";

import { useEffect, useId, useRef } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";

import { Button } from "@/shared/components/Button";
import { FormField } from "@/shared/components/FormField";
import { Select } from "@/shared/components/Select";
import { toast } from "@/shared/components/Toaster";

import {
  getApiErrorMessage,
  getApiErrorStatus,
} from "@/shared/api/apiError";

import { useCreateReport } from "../hooks/useCreateReport";

import {
  reportSchema,
  type ReportFormValues,
} from "../schemas/reportSchemas";

import type {
  ReportReason,
  ReportTargetType,
} from "../types";

import styles from "./ReportDialog.module.css";

const REPORT_REASON_LABELS: Record<ReportReason, string> = {
  FAKE_OR_MISLEADING: "Conținut fals sau înșelător",
  SUSPECTED_FRAUD: "Suspiciune de fraudă",
  DUPLICATE: "Conținut duplicat",
  OFFENSIVE: "Conținut ofensator",
  PHOTOS_NOT_MATCHING: "Fotografiile nu corespund",
  ALREADY_RENTED_OR_UNAVAILABLE: "Deja închiriat sau indisponibil",
  OTHER: "Alt motiv",
};

interface ReportDialogProps {
  open: boolean;
  targetType: ReportTargetType;
  targetId: number;
  onClose: () => void;
}

// Intoarce mesajul corespunzator erorii de raportare.
function getReportErrorMessage(error: unknown): string {
  const status = getApiErrorStatus(error);

  switch (status) {
    case 403:
      return "Nu ai permisiunea de a raporta acest element.";

    case 409:
      return "Ai deja un raport deschis pentru acest element.";

    case 429:
      return "Ai atins limita de raportări. Încearcă mai târziu.";

    case 404:
      return "Elementul sau serviciul de raportare nu este disponibil.";

    default:
      return getApiErrorMessage(
        error,
        "Raportul nu a putut fi trimis. Încearcă din nou."
      );
  }
}

// Afiseaza dialogul modal pentru raportarea unui element.
export function ReportDialog({
                               open,
                               targetType,
                               targetId,
                               onClose,
                             }: ReportDialogProps) {
  const dialogRef = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  const reasonId = useId();
  const commentId = useId();

  const mutation = useCreateReport();

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<ReportFormValues>({
    resolver: zodResolver(reportSchema),
    defaultValues: {
      comment: "",
    },
  });

  // Deschide sau inchide dialogul nativ.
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

  const title =
    targetType === "LISTING"
      ? "Raportează anunțul"
      : "Raportează cererea";

  // Reseteaza formularul si inchide dialogul.
  function closeDialog() {
    if (mutation.isPending) return;

    reset();
    mutation.reset();
    onClose();
  }

  // Trimite datele validate catre backend.
  function onSubmit(values: ReportFormValues) {
    if (mutation.isPending) return;

    mutation.mutate(
      {
        targetType,
        targetId,
        reason: values.reason,
        comment: values.comment?.trim() || null,
      },
      {
        onSuccess: () => {
          toast.success("Raportul a fost trimis cu succes.");
          reset();
          mutation.reset();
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
          onSubmit={handleSubmit(onSubmit)}
          noValidate
        >
          <h2 id={titleId} className={styles.title}>
            {title}
          </h2>

          <p className={styles.message}>
            Selectează motivul pentru care dorești să
            raportezi acest element.
          </p>

          <FormField
            label="Motivul raportării"
            htmlFor={reasonId}
            required
            error={errors.reason?.message}
          >
            <Select
              id={reasonId}
              defaultValue=""
              invalid={!!errors.reason}
              disabled={mutation.isPending}
              aria-required="true"
              aria-describedby={
                errors.reason
                  ? `${reasonId}-error`
                  : undefined
              }
              {...register("reason")}
            >
              <option value="" disabled>
                Alege un motiv
              </option>

              {Object.entries(REPORT_REASON_LABELS).map(
                ([value, label]) => (
                  <option key={value} value={value}>
                    {label}
                  </option>
                )
              )}
            </Select>
          </FormField>

          <FormField
            label="Comentariu (opțional)"
            htmlFor={commentId}
            hint="Maximum 500 de caractere."
            error={errors.comment?.message}
          >
            <textarea
              id={commentId}
              rows={4}
              maxLength={500}
              disabled={mutation.isPending}
              placeholder="Descrie problema întâlnită..."
              className={`${styles.textarea} ${
                errors.comment ? styles.invalid : ""
              }`}
              aria-invalid={!!errors.comment}
              aria-describedby={
                errors.comment
                  ? `${commentId}-error`
                  : `${commentId}-hint`
              }
              {...register("comment")}
            />
          </FormField>

          {mutation.isError && (
            <p className={styles.error} role="alert">
              {getReportErrorMessage(mutation.error)}
            </p>
          )}

          <div className={styles.actions}>
            <Button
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
              Trimite raportul
            </Button>
          </div>
        </form>
      )}
    </dialog>
  );
}
