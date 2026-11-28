"use client";

import { useEffect, useRef } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Button } from "@/shared/components/Button";
import { FormField } from "@/shared/components/FormField";
import { Select } from "@/shared/components/Select";
import { BLOCK_REASON_LABELS, type BlockReason } from "@/shared/types/moderation";
import { blockContentSchema, type BlockContentFormValues } from "../schemas/moderationSchemas";
import styles from "./BlockContentDialog.module.css";

export interface BlockContentDialogProps {
  open: boolean;
  title: string;
  message: string;
  confirmLabel?: string;
  /** Motivele din lista; se dau ca proprietate ca dialogul sa fie folosit si la cereri (etapa 2.3). */
  reasons: BlockReason[];
  loading?: boolean;
  onConfirm: (values: BlockContentFormValues) => void;
  onCancel: () => void;
}

/** Dialog modal (elementul nativ `<dialog>`) pentru blocare: motiv obligatoriu si comentariu optional. */
export function BlockContentDialog(props: BlockContentDialogProps) {
  const { open, loading = false, onCancel } = props;
  const dialogRef = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;
    if (open && !dialog.open) dialog.showModal();
    if (!open && dialog.open) dialog.close();
  }, [open]);

  return (
    <dialog
      ref={dialogRef}
      className={styles.dialog}
      aria-labelledby="block-content-title"
      aria-describedby="block-content-message"
      onCancel={(event) => {
        event.preventDefault();
        if (!loading) onCancel();
      }}
      onClick={(event) => {
        if (event.target === dialogRef.current && !loading) onCancel();
      }}
    >
      {open && <BlockContentForm {...props} />}
    </dialog>
  );
}

function BlockContentForm({
  title,
  message,
  confirmLabel = "Blochează",
  reasons,
  loading = false,
  onConfirm,
  onCancel,
}: BlockContentDialogProps) {
  // Formularul se monteaza la deschidere si dispare la inchidere, deci porneste mereu gol.
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<BlockContentFormValues>({
    resolver: zodResolver(blockContentSchema),
    defaultValues: { comment: "" },
  });

  return (
    <form className={styles.body} onSubmit={handleSubmit(onConfirm)} noValidate>
      <h2 id="block-content-title" className={styles.title}>
        {title}
      </h2>
      <p id="block-content-message" className={styles.message}>
        {message}
      </p>

      <FormField label="Motiv" htmlFor="block-reason" required error={errors.reason?.message}>
        <Select
          id="block-reason"
          invalid={!!errors.reason}
          aria-describedby={errors.reason ? "block-reason-error" : undefined}
          defaultValue=""
          {...register("reason")}
        >
          <option value="" disabled>
            Alege un motiv
          </option>
          {reasons.map((reason) => (
            <option key={reason} value={reason}>
              {BLOCK_REASON_LABELS[reason]}
            </option>
          ))}
        </Select>
      </FormField>

      <FormField
        label="Comentariu (opțional)"
        htmlFor="block-comment"
        hint="Proprietarul îl vede împreună cu motivul. Maximum 500 de caractere."
        error={errors.comment?.message}
      >
        <textarea
          id="block-comment"
          rows={4}
          className={`${styles.textarea} ${errors.comment ? styles.invalid : ""}`}
          aria-invalid={errors.comment ? true : undefined}
          aria-describedby={errors.comment ? "block-comment-error" : "block-comment-hint"}
          {...register("comment")}
        />
      </FormField>

      <div className={styles.actions}>
        <Button variant="secondary" disabled={loading} onClick={onCancel}>
          Anulează
        </Button>
        <Button type="submit" variant="danger" loading={loading}>
          {confirmLabel}
        </Button>
      </div>
    </form>
  );
}
