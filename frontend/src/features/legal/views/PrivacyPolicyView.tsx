import Link from "next/link";

import styles from "./PrivacyPolicyView.module.css";

// Afiseaza informatiile despre prelucrarea documentelor de verificare.
export function PrivacyPolicyView() {
  return (
    <main className={styles.page}>
      <header className={styles.header}>
        <h1 className={styles.title}>
          Politica de confidențialitate
        </h1>

        <p className={styles.introduction}>
          Informații privind prelucrarea și protejarea
          documentelor utilizate în procesul de
          verificare pe platforma KeySwap.
        </p>
      </header>

      <section className={styles.section}>
        <h2>1. Scopul prelucrării documentelor</h2>

        <p>
          Documentele încărcate de proprietari sunt
          utilizate pentru verificarea identității
          acestora și a proprietăților publicate
          pe platformă.
        </p>

        <p>
          Verificarea este realizată manual de
          către administratorii autorizați.
        </p>
      </section>

      <section className={styles.section}>
        <h2>2. Datele colectate</h2>

        <ul className={styles.items}>
          <li>Cartea de identitate – față și verso.</li>
          <li>Extrasul de carte funciară.</li>
          <li>Numărul cadastral al proprietății.</li>
          <li>Data acordării consimțământului.</li>
          <li>
            Informațiile privind statusul și
            istoricul verificării.
          </li>
        </ul>

        <div className={styles.notice}>
          Recomandăm acoperirea CNP-ului înainte
          de încărcarea documentelor de identitate.
        </div>
      </section>

      <section className={styles.section}>
        <h2>3. Consimțământul utilizatorului</h2>

        <p>
          Înainte de transmiterea documentelor
          de identitate, proprietarul trebuie să
          își exprime consimțământul explicit
          pentru prelucrarea acestora în scopul
          verificării.
        </p>

        <p>
          Data acordării consimțământului este
          înregistrată în cadrul cererii de
          verificare.
        </p>
      </section>

      <section className={styles.section}>
        <h2>4. Protejarea documentelor</h2>

        <p>
          Documentele de verificare beneficiază
          de următoarele măsuri de protecție:
        </p>

        <ul className={styles.items}>
          <li>Stocare într-un spațiu privat.</li>
          <li>Criptarea documentelor stocate.</li>
          <li>
            Acces restricționat administratorilor
            autorizați.
          </li>
          <li>
            Înregistrarea fiecărei accesări
            în istoricul verificării.
          </li>
          <li>
            Documentele nu sunt disponibile public.
          </li>
        </ul>
      </section>

      <section className={styles.section}>
        <h2>5. Perioada de păstrare</h2>

        <p>
          Documentele sunt păstrate doar pe
          perioada necesară procesului de
          verificare.
        </p>

        <ul className={styles.items}>
          <li>
            Documentele sunt șterse după
            luarea deciziei de verificare.
          </li>
          <li>
            Dacă nu a fost luată o decizie,
            documentele sunt șterse după
            30 de zile.
          </li>
        </ul>

        <p>
          Rezultatul verificării și istoricul
          acțiunilor sunt gestionate separat
          de documentele încărcate.
        </p>
      </section>

      <section className={styles.section}>
        <h2>6. Ștergerea documentelor</h2>

        <p>
          Proprietarul poate solicita ștergerea
          documentelor încărcate din secțiunea
          dedicată verificărilor din contul său.
        </p>

        <Link
          href="/profile/verification"
          className={styles.link}
        >
          Accesează verificările mele
        </Link>
      </section>

      <section className={styles.section}>
        <h2>7. Informații suplimentare</h2>

        <p>
          Pentru detalii privind procesul de
          verificare și semnificația statusurilor,
          consultă pagina:
        </p>

        <Link
          href="/how-we-verify"
          className={styles.link}
        >
          Cum verificăm anunțurile
        </Link>
      </section>
    </main>
  );
}
