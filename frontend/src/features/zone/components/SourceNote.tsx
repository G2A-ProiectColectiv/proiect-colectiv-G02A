import { MapAttribution } from "@/shared/map";
import styles from "./SourceNote.module.css";

/** Sursa datelor și avertismentul despre exactitatea lor (ZONA-08), cu atribuirea OSM (GEOD-07). */
export function SourceNote() {
  return (
    <aside className={styles.note} aria-label="Sursa datelor">
      <p className={styles.text}>
        <strong>Sursa datelor.</strong> Locurile vin din OpenStreetMap, iar timpul pe jos este
        estimat. Pot lipsi locuri sau orele pot diferi în realitate. Verifică înainte să te bazezi
        pe ele.
      </p>
      <MapAttribution variant="inline" providers={["Rute: OpenRouteService"]} />
    </aside>
  );
}
