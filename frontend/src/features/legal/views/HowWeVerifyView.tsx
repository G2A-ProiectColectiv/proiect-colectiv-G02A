import Link from "next/link";

import styles from "./HowWeVerifyView.module.css";

// Prezinta public procesul de verificare a proprietarilor si proprietatilor.
export function HowWeVerifyView() {
  return (
    <main className={styles.page}>
      <header className={styles.header}>
        <h1 className={styles.title}>
          Cum verificăm anunțurile
        </h1>

        <p className={styles.introduction}>
          Pentru a crește încrederea între proprietari
          și chiriași, platforma permite verificarea
          manuală a identității proprietarilor și a
          proprietăților publicate.
        </p>
      </header>

      <section className={styles.section}>
        <h2 className={styles.sectionTitle}>
          Ce înseamnă verificările?
        </h2>

        <div className={styles.grid}>
          <article className={styles.card}>
            <span className={styles.badge}>
              Identitate verificată
            </span>

            <p>
              Un administrator a verificat documentul
              de identitate al proprietarului și a
              comparat numele din document cu
              informațiile din cont.
            </p>
          </article>

          <article className={styles.card}>
            <span className={styles.badge}>
              Proprietate verificată
            </span>

            <p>
              Un administrator a verificat extrasul
              de carte funciară și a comparat
              informațiile relevante cu datele
              proprietarului și ale anunțului.
            </p>
          </article>
        </div>

        <div className={styles.notice}>
          Verificarea nu reprezintă o garanție
          privind starea locuinței, corectitudinea
          tuturor informațiilor din anunț sau
          siguranța unei tranzacții.
        </div>
      </section>

      <section className={styles.section}>
        <h2 className={styles.sectionTitle}>
          Cum se desfășoară verificarea?
        </h2>

        <ol className={styles.steps}>
          <li>
            <strong>Depunerea documentelor</strong>

            <p>
              Proprietarul încarcă documentele
              necesare verificării identității.
              După aprobarea identității, poate
              solicita verificarea proprietății.
            </p>
          </li>

          <li>
            <strong>Analiza documentelor</strong>

            <p>
              Un administrator examinează documentele
              și compară informațiile cu datele
              existente în platformă.
            </p>
          </li>

          <li>
            <strong>Comunicarea deciziei</strong>

            <p>
              Proprietarul este informat despre
              aprobarea sau respingerea cererii.
              În cazul respingerii, acesta primește
              și motivul deciziei.
            </p>
          </li>
        </ol>
      </section>

      <section className={styles.section}>
        <h2 className={styles.sectionTitle}>
          Ce documente sunt necesare?
        </h2>

        <div className={styles.grid}>
          <article className={styles.card}>
            <h3>Verificarea identității</h3>

            <ul className={styles.items}>
              <li>Cartea de identitate – față.</li>
              <li>Cartea de identitate – verso.</li>
              <li>
                Consimțământul pentru prelucrarea
                documentelor.
              </li>
            </ul>

            <p>
              Recomandăm acoperirea CNP-ului înainte
              de încărcarea documentelor.
            </p>
          </article>

          <article className={styles.card}>
            <h3>Verificarea proprietății</h3>

            <ul className={styles.items}>
              <li>Extrasul de carte funciară.</li>
              <li>
                Identitatea proprietarului trebuie
                să fie deja verificată.
              </li>
            </ul>

            <p>
              Un număr cadastral aprobat nu poate
              fi utilizat pentru verificare de
              către un alt cont.
            </p>
          </article>
        </div>

        <p className={styles.secondary}>
          Sunt acceptate documente JPG, PNG sau PDF,
          cu o dimensiune de maximum 10 MB per fișier.
          Situațiile speciale, precum coproprietatea,
          reprezentarea prin procură sau proprietățile
          deținute de firme, nu sunt acoperite în
          această versiune.
        </p>
      </section>

      <section className={styles.section}>
        <h2 className={styles.sectionTitle}>
          Cum sunt protejate documentele?
        </h2>

        <ul className={styles.items}>
          <li>
            Documentele sunt stocate în format
            criptat, într-un spațiu privat.
          </li>

          <li>
            Accesul este permis doar administratorilor
            autorizați.
          </li>

          <li>
            Fiecare accesare a documentelor este
            înregistrată în istoricul verificării.
          </li>

          <li>
            Documentele nu sunt disponibile public.
          </li>

          <li>
            Documentele sunt șterse după luarea
            deciziei sau după 30 de zile dacă
            verificarea nu a fost soluționată.
          </li>

          <li>
            Proprietarul poate solicita ștergerea
            documentelor încărcate.
          </li>
        </ul>
      </section>

      <section className={styles.section}>
        <h2 className={styles.sectionTitle}>
          Cât timp este valabilă o verificare?
        </h2>

        <p>
          Verificările aprobate au o perioadă de
          valabilitate de 12 luni. Proprietarul este
          notificat cu o lună înainte de expirare.
        </p>

        <p>
          Verificarea poate fi retrasă sau anulată
          înainte de expirare în următoarele situații:
        </p>

        <ul className={styles.items}>
          <li>
            Schimbarea numelui proprietarului.
          </li>

          <li>
            Modificarea locației proprietății
            cu mai mult de 100 de metri.
          </li>

          <li>
            Schimbarea tipului proprietății.
          </li>

          <li>
            Retragerea verificării de către
            un administrator.
          </li>
        </ul>
      </section>

      <section className={styles.section}>
        <h2 className={styles.sectionTitle}>
          Informații suplimentare
        </h2>

        <p>
          Pentru mai multe informații despre
          prelucrarea datelor personale, consultă{" "}
          <Link
            href="/privacy"
            className={styles.link}
          >
            Politica de confidențialitate
          </Link>
          .
        </p>
      </section>
    </main>
  );
}
