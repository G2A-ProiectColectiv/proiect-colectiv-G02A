"use client";

import { useEffect, useRef, useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { getApiErrorMessage, getApiErrorStatus, getFieldErrors } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { FormField } from "@/shared/components/FormField";
import { Icon } from "@/shared/components/Icon";
import { Input } from "@/shared/components/Input";
import { Spinner } from "@/shared/components/Spinner";
import { toast } from "@/shared/components/Toaster";
import { useAdminUser } from "../hooks/useAdminUser";
import { useUpdateUser } from "../hooks/useUpdateUser";
import { editUserSchema, type EditUserFormValues } from "../schemas/adminUserSchemas";
import type { AdminUser } from "../types";
import styles from "./EditUserDialog.module.css";

export interface EditUserDialogProps {
  /** Utilizatorul editat; `null` = dialog inchis. */
  userId: number | null;
  onClose: () => void;
}

const FIELDS = ["firstName", "lastName", "email", "phone", "bio"] as const;

function isFormField(field: string): field is (typeof FIELDS)[number] {
  return (FIELDS as readonly string[]).includes(field);
}

/** Dialog modal (elementul nativ `<dialog>`) pentru editarea datelor unui utilizator (ADM-06). */
export function EditUserDialog({ userId, onClose }: EditUserDialogProps) {
  const open = userId !== null;
  const dialogRef = useRef<HTMLDialogElement>(null);
  const [saving, setSaving] = useState(false);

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
      aria-labelledby="edit-user-title"
      onCancel={(event) => {
        event.preventDefault();
        if (!saving) onClose();
      }}
      onClick={(event) => {
        if (event.target === dialogRef.current && !saving) onClose();
      }}
    >
      {userId !== null && (
        <EditUserContent userId={userId} onClose={onClose} onSavingChange={setSaving} />
      )}
    </dialog>
  );
}

interface EditUserContentProps {
  userId: number;
  onClose: () => void;
  onSavingChange: (saving: boolean) => void;
}

function EditUserContent({ userId, onClose, onSavingChange }: EditUserContentProps) {
  const query = useAdminUser(userId);

  return (
    <div className={styles.body}>
      <h2 id="edit-user-title" className={styles.title}>
        Editează utilizatorul
      </h2>

      {query.isPending && (
        <div className={styles.center}>
          <Spinner />
        </div>
      )}

      {query.isError && (
        <>
          <p className={styles.banner} role="alert">
            <Icon name="alert" size={20} />
            {getApiErrorMessage(query.error, "Nu am putut încărca utilizatorul.")}
          </p>
          <div className={styles.actions}>
            <Button variant="secondary" onClick={onClose}>
              Închide
            </Button>
            <Button onClick={() => query.refetch()}>Încearcă din nou</Button>
          </div>
        </>
      )}

      {query.data && (
        <EditUserForm
          user={query.data}
          onClose={onClose}
          onSavingChange={onSavingChange}
        />
      )}
    </div>
  );
}

interface EditUserFormProps {
  user: AdminUser;
  onClose: () => void;
  onSavingChange: (saving: boolean) => void;
}

function EditUserForm({ user, onClose, onSavingChange }: EditUserFormProps) {
  const {
    register,
    handleSubmit,
    setError,
    formState: { errors },
  } = useForm<EditUserFormValues>({
    resolver: zodResolver(editUserSchema),
    defaultValues: {
      firstName: user.firstName,
      lastName: user.lastName,
      email: user.email,
      phone: user.phone ?? "",
      bio: user.bio ?? "",
    },
  });
  const [formError, setFormError] = useState<string | null>(null);
  const { mutate, isPending } = useUpdateUser();

  useEffect(() => {
    onSavingChange(isPending);
    return () => onSavingChange(false);
  }, [isPending, onSavingChange]);

  const onSubmit = handleSubmit((values) => {
    setFormError(null);
    mutate(
      {
        id: user.id,
        request: {
          firstName: values.firstName,
          lastName: values.lastName,
          email: values.email,
          phone: values.phone || null,
          bio: values.bio || null,
        },
      },
      {
        onSuccess: () => {
          toast.success("Datele utilizatorului au fost salvate.");
          onClose();
        },
        onError: (error) => {
          // Emailul folosit de alt cont apare la campul email (ADM-06).
          if (getApiErrorStatus(error) === 409) {
            setError("email", { message: "Acest email este folosit de alt cont." });
            return;
          }

          let handled = false;
          for (const [field, message] of Object.entries(getFieldErrors(error))) {
            if (isFormField(field)) {
              setError(field, { message });
              handled = true;
            }
          }
          if (!handled) setFormError(getApiErrorMessage(error));
        },
      },
    );
  });

  return (
    <form className={styles.form} onSubmit={onSubmit} noValidate>
      {formError && (
        <p className={styles.banner} role="alert">
          <Icon name="alert" size={20} />
          {formError}
        </p>
      )}

      <div className={styles.pair}>
        <FormField label="Prenume" htmlFor="edit-firstName" error={errors.firstName?.message}>
          <Input
            id="edit-firstName"
            autoComplete="off"
            invalid={!!errors.firstName}
            aria-describedby={errors.firstName ? "edit-firstName-error" : undefined}
            {...register("firstName")}
          />
        </FormField>
        <FormField label="Nume" htmlFor="edit-lastName" error={errors.lastName?.message}>
          <Input
            id="edit-lastName"
            autoComplete="off"
            invalid={!!errors.lastName}
            aria-describedby={errors.lastName ? "edit-lastName-error" : undefined}
            {...register("lastName")}
          />
        </FormField>
      </div>

      <FormField label="Email" htmlFor="edit-email" error={errors.email?.message}>
        <Input
          id="edit-email"
          type="email"
          autoComplete="off"
          invalid={!!errors.email}
          aria-describedby={errors.email ? "edit-email-error" : undefined}
          {...register("email")}
        />
      </FormField>

      <FormField
        label="Telefon"
        htmlFor="edit-phone"
        hint="07XXXXXXXX sau +407XXXXXXXX"
        error={errors.phone?.message}
      >
        <Input
          id="edit-phone"
          type="tel"
          autoComplete="off"
          invalid={!!errors.phone}
          aria-describedby={errors.phone ? "edit-phone-error" : "edit-phone-hint"}
          {...register("phone")}
        />
      </FormField>

      <FormField label="Descriere" htmlFor="edit-bio" error={errors.bio?.message}>
        <textarea
          id="edit-bio"
          rows={4}
          className={`${styles.textarea} ${errors.bio ? styles.invalid : ""}`}
          aria-invalid={errors.bio ? true : undefined}
          aria-describedby={errors.bio ? "edit-bio-error" : undefined}
          {...register("bio")}
        />
      </FormField>

      <p className={styles.note}>
        Rolul și parola nu pot fi schimbate din panoul de administrare.
      </p>

      <div className={styles.actions}>
        <Button variant="secondary" disabled={isPending} onClick={onClose}>
          Anulează
        </Button>
        <Button type="submit" loading={isPending}>
          Salvează
        </Button>
      </div>
    </form>
  );
}
