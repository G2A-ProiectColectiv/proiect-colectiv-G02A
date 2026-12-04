"use client";

import { useState } from "react";
import { CurrencySelect, type CurrencyValue } from "./CurrencySelect";
import { FormField } from "./FormField";
import { Input } from "./Input";
import styles from "./CurrencyRangeFields.module.css";

interface RangeField {
  name: string;
  label: string;
  defaultValue?: number;
}

export interface CurrencyRangeFieldsProps {
  idPrefix: string;
  defaultCurrency?: "RON" | "EUR";
  min: RangeField;
  max: RangeField;
}

/**
 * Moneda plus intervalul de preț sau de buget. Câmpurile se activează abia după alegerea
 * monedei (CAUT-17); cele dezactivate nu ajung în `FormData`.
 */
export function CurrencyRangeFields({
  idPrefix,
  defaultCurrency,
  min,
  max,
}: CurrencyRangeFieldsProps) {
  const [currency, setCurrency] = useState<CurrencyValue>(defaultCurrency ?? "");

  return (
    <div className={styles.group}>
      <CurrencySelect name="currency" value={currency} onChange={setCurrency} />

      <div className={styles.pair}>
        {[min, max].map((field) => (
          <FormField key={field.name} label={field.label} htmlFor={`${idPrefix}-${field.name}`}>
            <Input
              id={`${idPrefix}-${field.name}`}
              name={field.name}
              type="number"
              min={0}
              inputMode="decimal"
              disabled={!currency}
              placeholder={currency ? undefined : "Alege moneda"}
              defaultValue={field.defaultValue}
            />
          </FormField>
        ))}
      </div>

      {!currency && (
        <p className={styles.hint}>
          Câmpurile se activează după ce alegi RON sau EUR. Sortarea după sumă cere și ea moneda.
        </p>
      )}
    </div>
  );
}
