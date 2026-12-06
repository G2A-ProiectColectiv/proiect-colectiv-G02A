"use client";

import { useId, useRef, useState, type FormEvent } from "react";
import { Controller, useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";

import { Button } from "@/shared/components/Button";
import { FormField } from "@/shared/components/FormField";
import { getApiErrorMessage } from "@/shared/api/apiError";

import { useSubmitProperty } from "../hooks/useSubmitProperty";
import {
  propertyVerificationSchema,
  type PropertyVerificationFormValues,
} from "../schemas/verificationSchemas";

import styles from "./PropertyVerificationForm.module.css";

interface PropertyVerificationFormProps {
  listingId: number;
}

export function PropertyVerificationForm({
                                           listingId,
                                         }: PropertyVerificationFormProps) {
  const formId = useId();
  const formRef = useRef<HTMLFormElement>(null);

  const [formError, setFormError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);

  const {
    control,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<PropertyVerificationFormValues>({
    resolver: zodResolver(propertyVerificationSchema),
    defaultValues: {
      listingId,
    },
  });

  const { mutate, isPending, reset: resetMutation } =
    useSubmitProperty();

  // Trimite documentul de proprietate pentru anuntul selectat.
  const onSubmit = (event: FormEvent<HTMLFormElement>) => {
    void handleSubmit((values) => {
      setFormError(null);
      setSuccess(false);

      mutate(
        { ...values, listingId },
        {
          onSuccess: () => {
            reset({ listingId });
            formRef.current?.reset();
            setSuccess(true);
            resetMutation();
          },

          onError: (error) => {
            setFormError(
              getApiErrorMessage(
                error,
                "Documentul nu a putut fi trimis. Încearcă din nou."
              )
            );

            resetMutation();
          },
        }
      );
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
          Verificarea proprietății
        </h2>

        <p className={styles.description}>
          Încarcă extrasul de carte funciară pentru
          proprietatea asociată acestui anunț.
        </p>
      </div>

      <div className={styles.notice}>
        <strong>Informații despre document</strong>

        <p>
          Asigură-te că documentul este lizibil și că
          informațiile despre proprietate corespund
          datelor din anunț.
        </p>
      </div>

      {formError && (
        <p className={styles.error} role="alert">
          {formError}
        </p>
      )}

      {success && (
        <p className={styles.success} role="status">
          Documentul a fost trimis spre verificare.
        </p>
      )}

      <fieldset
        className={styles.fields}
        disabled={isPending}
      >
        <FormField
          label="Extras de carte funciară"
          htmlFor={`${formId}-document`}
          error={errors.landRegistry?.message}
        >
          <Controller
            name="landRegistry"
            control={control}
            render={({ field }) => (
              <input
                id={`${formId}-document`}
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
                aria-invalid={!!errors.landRegistry}
                aria-describedby={`${formId}-document-hint`}
              />
            )}
          />

          <p
            id={`${formId}-document-hint`}
            className={styles.hint}
          >
            JPG, PNG sau PDF. Maximum 10 MB.
          </p>
        </FormField>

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
