"use client";

import { getApiErrorMessage } from "@/shared/api/apiError";
import { Icon } from "@/shared/components/Icon";
import { Spinner } from "@/shared/components/Spinner";
import { useNearbyPlaces } from "../hooks/useNearbyPlaces";
import { formatRelativeTime } from "../utils/formatters";
import { ComputingNotice } from "./ComputingNotice";
import { NearbyResults } from "./NearbyResults";
import { NoPlacesFound } from "./NoPlacesFound";
import { ZoneUnavailable } from "./ZoneUnavailable";
import styles from "./NearbySection.module.css";

export interface NearbySectionProps {
  listingId: number;
  /** `[latitudine, longitudine]` ale anunțului: originea traseelor. */
  position: [number, number];
  /** Prețul afișat pe pinul anunțului (ex. „450 €”). */
  priceLabel: string;
}

/**
 * „În apropiere” (etapele 2.12 și 2.13): cele mai apropiate locuri din fiecare categorie, harta cu
 * traseele și sursa datelor. Datele se calculează în fundal, deci secțiunea are și stările
 * „Se calculează…”, „Indisponibil” și „Nimic în apropiere”; restul paginii nu depinde de ele.
 */
export function NearbySection({ listingId, position, priceLabel }: NearbySectionProps) {
  const query = useNearbyPlaces(listingId);
  const computedAt = query.data?.status === "READY" ? query.data.computedAt : null;

  function renderContent() {
    if (query.isPending) {
      return (
        <div className={styles.loading}>
          <Spinner label="Se încarcă locurile din apropiere" />
        </div>
      );
    }

    if (query.isError) {
      return (
        <ZoneUnavailable
          description={getApiErrorMessage(query.error)}
          onRetry={() => query.refetch()}
          retrying={query.isFetching}
        />
      );
    }

    const data = query.data;
    if (data.status === "COMPUTING") return <ComputingNotice />;
    if (data.status === "UNAVAILABLE") return <ZoneUnavailable lastAttemptAt={data.lastAttemptAt} />;

    const categories = data.categories ?? [];
    const hasPlaces = categories.some((category) => category.places.length > 0);
    if (!hasPlaces) return <NoPlacesFound />;

    return (
      <NearbyResults
        listingId={listingId}
        position={position}
        priceLabel={priceLabel}
        categories={categories}
      />
    );
  }

  return (
    <section className={styles.section} aria-labelledby="nearby-title">
      <header className={styles.header}>
        <div className={styles.titles}>
          <h2 id="nearby-title" className={styles.title}>
            În apropiere
          </h2>
          <p className={styles.subtitle}>
            Cele mai apropiate 3 locuri din fiecare categorie, cu timpul pe jos.
          </p>
        </div>
        {computedAt && (
          <span className={styles.computedAt}>
            <Icon name="check" size={14} />
            Calculat {formatRelativeTime(computedAt)}
          </span>
        )}
      </header>

      {renderContent()}
    </section>
  );
}
