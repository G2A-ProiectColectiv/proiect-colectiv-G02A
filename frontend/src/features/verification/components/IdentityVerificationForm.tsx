"use client";

import { useId, useRef, useState, type FormEvent } from "react";
import Link from "next/link";
import { Controller, useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";

import { Button } from "@/shared/components/Button";
import { FormField } from "@/shared/components/FormField";
import { getApiErrorMessage } from "@/shared/api/apiError";

import { useSubmitIdentity } from "../hooks/useSubmitIdentity";
import {
  identityVerificationSchema,
  type IdentityVerificationFormValues,
} from "../schemas/verificationSchemas";

import styles from "./IdentityVerificationForm.module.css";

export function IdentityVerificationForm() {
  const formId = useId();
  const formRef = useRef<HTMLFormElement>(null);

  const [formError, setFormError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);

  const {
    control,
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<IdentityVerificationFormValues>({
    resolver: zodResolver(identityVerificationSchema),
    defaultValues: {
      consent: false,
    },
  });

  const { mutate, isPending, reset: resetMutation } =
    useSubmitIdentity();

  // Trimite documentele validate catre backend.
  // Trimite documentele validate catre backend.
  const onSubmit = (event: FormEvent<HTMLFormElement>) => {
    void handleSubmit((values) => {
      setFormError(null);
      setSuccess(false);

      mutate(values, {
        onSuccess: () => {
          reset({ consent: false });
          formRef.current?.reset();
          setSuccess(true);
          resetMutation();
        },

        onError: (error) => {
          setFormError(
            getApiErrorMessage(
              error,
              "Documentele nu au putut fi trimise. Încearcă din nou."
            )
          );

          resetMutation();
        },
      });
    })(event);
  };

  return (
    <form
      ref={formRef}
      className={styles.form}
      onSubmit={onSubmit}
      noValidate
    >
      <div className={styles.header}>
        <h2 className={styles.title}>
          Verificarea identității
        </h2>

        <p className={styles.description}>
          Încarcă fotografii sau copii ale documentului
          tău de identitate pentru a solicita verificarea.
        </p>
      </div>

      <div className={styles.notice}>
        <strong>Protejează-ți datele personale</strong>

        <p>
          Îți recomandăm să acoperi CNP-ul înainte de
          încărcarea documentelor. Asigură-te că
          informațiile necesare verificării rămân lizibile.
        </p>
      </div>

      {formError && (
        <p className={styles.error} role="alert">
          {formError}
        </p>
      )}

      {success && (
        <p className={styles.success} role="status">
          Documentele au fost trimise spre verificare.
        </p>
      )}

      <fieldset
        className={styles.fields}
        disabled={isPending}
      >
        <FormField
          label="Carte de identitate – față"
          htmlFor={`${formId}-front`}
          error={errors.idFront?.message}
        >
          <Controller
            name="idFront"
            control={control}
            render={({ field }) => (
              <input
                id={`${formId}-front`}
                name={field.name}
                ref={field.ref}
                type="file"
                accept=".jpg,.jpeg,.png,.pdf"
                className={styles.fileInput}
                onBlur={field.onBlur}
                onChange={(event) => {
                  field.onChange(
                    event.target.files?.[0] ?? null
                  );
                }}
                aria-invalid={!!errors.idFront}
                aria-describedby={
                  errors.idFront
                    ? `${formId}-front-error`
                    : `${formId}-front-hint`
                }
              />
            )}
          />

          <p
            id={`${formId}-front-hint`}
            className={styles.hint}
          >
            JPG, PNG sau PDF. Maximum 10 MB.
          </p>
        </FormField>

        <FormField
          label="Carte de identitate – verso"
          htmlFor={`${formId}-back`}
          error={errors.idBack?.message}
        >
          <Controller
            name="idBack"
            control={control}
            render={({ field }) => (
              <input
                id={`${formId}-back`}
                name={field.name}
                ref={field.ref}
                type="file"
                accept=".jpg,.jpeg,.png,.pdf"
                className={styles.fileInput}
                onBlur={field.onBlur}
                onChange={(event) => {
                  field.onChange(
                    event.target.files?.[0] ?? null
                  );
                }}
                aria-invalid={!!errors.idBack}
                aria-describedby={
                  errors.idBack
                    ? `${formId}-back-error`
                    : `${formId}-back-hint`
                }
              />
            )}
          />

          <p
            id={`${formId}-back-hint`}
            className={styles.hint}
          >
            JPG, PNG sau PDF. Maximum 10 MB.
          </p>
        </FormField>

        <div className={styles.consentSection}>
          <div className={styles.consentRow}>
            <input
              id={`${formId}-consent`}
              type="checkbox"
              className={styles.checkbox}
              aria-invalid={!!errors.consent}
              aria-describedby={
                errors.consent
                  ? `${formId}-consent-error`
                  : undefined
              }
              {...register("consent")}
            />

            <label
              htmlFor={`${formId}-consent`}
              className={styles.consentLabel}
            >
              Sunt de acord cu prelucrarea documentelor
              mele în scopul verificării identității.
            </label>
          </div>

          <p className={styles.hint}>
            Pentru mai multe informații, consultă{" "}
            <Link
              href="/privacy"
              className={styles.link}
            >
              politica de confidențialitate
            </Link>
            .
          </p>

          {errors.consent && (
            <p
              id={`${formId}-consent-error`}
              className={styles.fieldError}
              role="alert"
            >
              {errors.consent.message}
            </p>
          )}
        </div>

        <Button
          type="submit"
          fullWidth
          loading={isPending}
          disabled={isPending}
        >
          Trimite spre verificare
        </Button>
      </fieldset>
    </form>
  );
}
