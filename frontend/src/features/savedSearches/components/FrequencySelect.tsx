import { Select } from "@/shared/components/Select";
import type { AlertFrequency } from "../types";
import styles from "./FrequencySelect.module.css";

const OPTIONS: { value: AlertFrequency; label: string; short: string; description: string }[] = [
  {
    value: "DAILY",
    label: "Zilnic",
    short: "Zilnic la 8:00",
    description: "Un rezumat în fiecare zi la 8:00.",
  },
  {
    value: "INSTANT",
    label: "Imediat",
    short: "Imediat",
    description: "Un email când apare un anunț nou potrivit.",
  },
  {
    value: "WEEKLY",
    label: "Săptămânal",
    short: "Săptămânal, luni la 8:00",
    description: "Un rezumat în fiecare luni la 8:00.",
  },
  {
    value: "OFF",
    label: "Fără alerte",
    short: "Fără alerte",
    description: "Păstrezi doar căutarea.",
  },
];

export interface FrequencySelectProps {
  id: string;
  value: AlertFrequency;
  onChange: (value: AlertFrequency) => void;
  /** `cards` (în dialoguri) arată fiecare opțiune cu explicația ei. */
  variant?: "list" | "cards";
  disabled?: boolean;
}

export function FrequencySelect({
  id,
  value,
  onChange,
  variant = "list",
  disabled = false,
}: FrequencySelectProps) {
  if (variant === "list") {
    return (
      <Select
        id={id}
        value={value}
        disabled={disabled}
        onChange={(event) => onChange(event.target.value as AlertFrequency)}
      >
        {/* Oprirea alertelor se face din comutatorul cardului, nu din listă. */}
        {OPTIONS.filter((option) => option.value !== "OFF").map((option) => (
          <option key={option.value} value={option.value}>
            {option.short}
          </option>
        ))}
      </Select>
    );
  }

  return (
    <fieldset className={styles.fieldset} disabled={disabled}>
      <legend className={styles.legend}>Alerte pe email</legend>
      {OPTIONS.map((option) => (
        <label key={option.value} className={styles.card}>
          <input
            type="radio"
            name={id}
            value={option.value}
            checked={value === option.value}
            onChange={() => onChange(option.value)}
          />
          <span className={styles.text}>
            <strong>{option.label}</strong>
            <span className={styles.description}>{option.description}</span>
          </span>
        </label>
      ))}
    </fieldset>
  );
}
