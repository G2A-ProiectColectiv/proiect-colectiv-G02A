"use client";

import { useState, type FormEvent, type ReactNode } from "react";
import { Button } from "@/shared/components/Button";
import { FormField } from "@/shared/components/FormField";
import { Input } from "@/shared/components/Input";
import {
  SEARCH_NAME_MAX_LENGTH,
  savedSearchSchema,
  type SavedSearchFormValues,
} from "../schemas/savedSearchSchemas";
import { FrequencySelect } from "./FrequencySelect";
import styles from "./SavedSearchForm.module.css";

export interface SavedSearchFormProps {
  initial: SavedSearchFormValues;
  loading: boolean;
  /** Eroarea venită de la server. */
  error?: string;
  /** Conținut deasupra câmpurilor (ex. ce filtre se salvează). */
  summary?: ReactNode;
  onSubmit: (values: SavedSearchFormValues) => void;
  onCancel: () => void;
}

/** Numele și frecvența; folosit la salvare și la editare. */
export function SavedSearchForm({
  initial,
  loading,
  error,
  summary,
  onSubmit,
  onCancel,
}: SavedSearchFormProps) {
  const [name, setName] = useState(initial.name);
  const [frequency, setFrequency] = useState(initial.frequency);
  const [nameError, setNameError] = useState<string>();

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const parsed = savedSearchSchema.safeParse({ name, frequency });
    setNameError(parsed.error?.issues[0]?.message);
    if (parsed.success) onSubmit(parsed.data);
  }

  return (
    <form className={styles.form} onSubmit={submit} noValidate>
      {summary}

      <FormField label="Nume" htmlFor="saved-search-name" error={nameError} required>
        <Input
          id="saved-search-name"
          value={name}
          maxLength={SEARCH_NAME_MAX_LENGTH}
          invalid={!!nameError}
          onChange={(event) => setName(event.target.value)}
        />
      </FormField>

      <FrequencySelect
        id="saved-search-frequency"
        variant="cards"
        value={frequency}
        onChange={setFrequency}
      />

      {error && (
        <p className={styles.error} role="alert">
          {error}
        </p>
      )}

      <div className={styles.actions}>
        <Button variant="secondary" disabled={loading} onClick={onCancel}>
          Anulează
        </Button>
        <Button type="submit" loading={loading}>
          Salvează
        </Button>
      </div>
    </form>
  );
}
