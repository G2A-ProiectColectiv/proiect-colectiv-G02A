"use client";

import { useEffect, useRef } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Button } from "@/shared/components/Button";
import { FormField } from "@/shared/components/FormField";
import { Select } from "@/shared/components/Select";
import { BLOCK_REASON_LABELS, type BlockReason } from "@/shared/types/moderation";
import { deleteContentSchema, type DeleteContentFormValues } from "../schemas/moderationSchemas";
import styles from "./DeleteContentDialog.module.css";

export interface DeleteContentDialogProps {
  open: boolean;
  title: string;
  message: string;
  confirmLabel?: string;
  /** Motivele din lista; se dau ca proprietate ca dialogul sa fie folosit si la cereri (etapa 2.3). */
  reasons: BlockReason[];
  loading?: boolean;
  onConfirm: (values: DeleteContentFormValues) => void;
  onCancel: () => void;
}

/** Dialog modal pentru stergere: confirmare si motiv obligatoriu (PADM-12). */
export function DeleteContentDialog(props: DeleteContentDialogProps) {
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
      aria-labelledby="delete-content-title"
      aria-describedby="delete-content-message"
      onCancel={(event) => {
        event.preventDefault();
        if (!loading) onCancel();
      }}
      onClick={(event) => {
        if (event.target === dialogRef.current && !loading) onCancel();
      }}
    >
      {open && <DeleteContentForm {...props} />}
    </dialog>
  );
}

function DeleteContentForm({
  title,
  message,
  confirmLabel = "Șterge",
  reasons,
  loading = false,
  onConfirm,
  onCancel,
}: DeleteContentDialogProps) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<DeleteContentFormValues>({ resolver: zodResolver(deleteContentSchema) });

  return (
    <form className={styles.body} onSubmit={handleSubmit(onConfirm)} noValidate>
      <h2 id="delete-content-title" className={styles.title}>
        {title}
      </h2>
      <p id="delete-content-message" className={styles.message}>
        {message}
      </p>

      <FormField label="Motiv" htmlFor="delete-reason" required error={errors.reason?.message}>
        <Select
          id="delete-reason"
          invalid={!!errors.reason}
          aria-describedby={errors.reason ? "delete-reason-error" : undefined}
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
