import Link from "next/link";

import type { AdminVerificationDetails } from "../types";

import styles from "./CompareDataPanel.module.css";

interface CompareDataPanelProps {
  verification: AdminVerificationDetails;
}

// Afiseaza datele contului si ale anuntului pentru comparatie.
export function CompareDataPanel({
                                   verification,
                                 }: CompareDataPanelProps) {
  const { applicant, listing, type } = verification;

  const isPropertyVerification = type === "PROPERTY";

  return (
    <section className={styles.card}>
      <div className={styles.header}>
        <h2 className={styles.title}>
          Compararea datelor
        </h2>

        <p className={styles.description}>
          Compară informațiile înregistrate în platformă
          cu cele din documentele încărcate.
        </p>
      </div>

      <section className={styles.section}>
        <div className={styles.sectionHeader}>
          <h3 className={styles.sectionTitle}>
            Datele proprietarului
          </h3>

          <Link
            href={`/admin/users/${applicant.id}`}
            className={styles.link}
          >
            Vezi contul
          </Link>
        </div>

        <dl className={styles.details}>
          <div className={styles.detail}>
            <dt>ID utilizator</dt>
            <dd>#{applicant.id}</dd>
          </div>

          <div className={styles.detail}>
            <dt>Prenume</dt>
            <dd>{applicant.firstName}</dd>
          </div>

          <div className={styles.detail}>
            <dt>Nume</dt>
            <dd>{applicant.lastName}</dd>
          </div>

          <div className={styles.detail}>
            <dt>Adresă de e-mail</dt>
            <dd>{applicant.email}</dd>
          </div>
        </dl>
      </section>

      {isPropertyVerification && (
        <section className={styles.section}>
          <div className={styles.sectionHeader}>
            <h3 className={styles.sectionTitle}>
              Datele anunțului
            </h3>

            {listing && (
              <Link
                href={`/admin/listings/${listing.id}`}
                className={styles.link}
              >
                Vezi anunțul
              </Link>
            )}
          </div>

          {listing ? (
            <dl className={styles.details}>
              <div className={styles.detail}>
                <dt>ID anunț</dt>
                <dd>#{listing.id}</dd>
              </div>

              <div className={styles.detail}>
                <dt>Titlu</dt>
                <dd>{listing.title}</dd>
              </div>

              <div className={styles.detail}>
                <dt>Localitate</dt>
                <dd>{listing.city}</dd>
              </div>

              <div className={styles.detail}>
                <dt>Adresă</dt>
                <dd>{listing.address}</dd>
              </div>

              <div className={styles.detail}>
                <dt>Tip proprietate</dt>
                <dd>{listing.propertyType}</dd>
              </div>

              {verification.cadastralNumber && (
                <div className={styles.detail}>
                  <dt>Număr cadastral</dt>
                  <dd>
                    {verification.cadastralNumber}
                  </dd>
                </div>
              )}
            </dl>
          ) : (
            <p className={styles.warning} role="alert">
              Datele anunțului nu sunt disponibile.
            </p>
          )}
        </section>
      )}

      <div className={styles.instructions}>
        <h3 className={styles.instructionsTitle}>
          Ce trebuie verificat?
        </h3>

        {isPropertyVerification ? (
          <ul className={styles.checklist}>
            <li>
              Numele proprietarului corespunde
              informațiilor din document.
            </li>

            <li>
              Adresa proprietății corespunde
              adresei din anunț.
            </li>

            <li>
              Documentul este lizibil și valabil.
            </li>

            <li>
              Numărul cadastral este identificabil.
            </li>
          </ul>
        ) : (
          <ul className={styles.checklist}>
            <li>
              Numele și prenumele din document
              corespund datelor contului.
            </li>

            <li>
              Documentul de identitate este lizibil.
            </li>

            <li>
              Documentul de identitate este valabil.
            </li>
          </ul>
        )}
      </div>
    </section>
  );
}
