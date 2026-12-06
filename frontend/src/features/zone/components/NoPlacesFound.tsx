import { Icon } from "@/shared/components/Icon";
import styles from "./NoPlacesFound.module.css";

/** Calculul s-a terminat, dar în razele căutate nu există niciun loc (ZONA-04). */
export function NoPlacesFound() {
  return (
    <div className={styles.card}>
      <span className={styles.icon}>
        <Icon name="search" size={22} />
      </span>
      <h3 className={styles.title}>Nu am găsit nimic în apropiere</h3>
      <p className={styles.text}>
        Pentru această adresă nu avem locuri în razele căutate. Poate zona nu este încă acoperită
        în hartă.
      </p>
    </div>
  );
}
