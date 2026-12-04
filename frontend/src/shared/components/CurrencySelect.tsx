import styles from "./CurrencySelect.module.css";

export type CurrencyValue = "" | "RON" | "EUR";

const OPTIONS: { value: CurrencyValue; label: string }[] = [
  { value: "", label: "Orice" },
  { value: "EUR", label: "EUR" },
  { value: "RON", label: "RON" },
];

export interface CurrencySelectProps {
  /** Numele câmpului în formular; trebuie să fie unic pe pagină. */
  name: string;
  value: CurrencyValue;
  onChange: (value: CurrencyValue) => void;
}

/** Alegerea monedei (RON / EUR); „Orice” înseamnă fără filtru de monedă. */
export function CurrencySelect({ name, value, onChange }: CurrencySelectProps) {
  return (
    <fieldset className={styles.fieldset}>
      <legend className={styles.legend}>Moneda</legend>
      <div className={styles.options}>
        {OPTIONS.map((option) => (
          <label key={option.label} className={styles.option}>
            <input
              type="radio"
              className={styles.input}
              name={name}
              value={option.value}
              checked={value === option.value}
              onChange={() => onChange(option.value)}
            />
            <span className={styles.label}>{option.label}</span>
          </label>
        ))}
      </div>
    </fieldset>
  );
}
