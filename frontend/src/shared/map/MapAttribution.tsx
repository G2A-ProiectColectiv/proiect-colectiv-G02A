import styles from "./MapAttribution.module.css";

export interface MapAttributionProps {
  /** Atribuirile altor furnizori folosiți pe hartă (ex. „Rute: OpenRouteService”). */
  providers?: string[];
  /**
   * `overlay` (implicit) stă în colțul hărții, ca element copil al lui `Map`.
   * `inline` se pune în pagină, lângă datele luate din aceleași surse.
   */
  variant?: "overlay" | "inline";
}

/**
 * Atribuirea cerută de furnizorii de hărți (GEOD-07): „© OpenStreetMap contributors” și,
 * unde e cazul, ceilalți furnizori. Apare pe fiecare hartă și secțiune care folosește datele lor.
 */
export function MapAttribution({ providers = [], variant = "overlay" }: MapAttributionProps) {
  return (
    <div className={variant === "overlay" ? styles.overlay : styles.inline}>
      ©{" "}
      <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener noreferrer">
        OpenStreetMap contributors
      </a>
      {providers.map((provider) => (
        <span key={provider}> · {provider}</span>
      ))}
    </div>
  );
}
