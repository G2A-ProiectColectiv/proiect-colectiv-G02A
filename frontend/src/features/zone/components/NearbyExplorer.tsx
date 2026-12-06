"use client";

import dynamic from "next/dynamic";
import { useMemo } from "react";
import { useRoute } from "../hooks/useRoute";
import type { CategorizedPlace, PlaceCategory, TravelMode } from "../types";
import { decodePolyline } from "../utils/decodePolyline";
import { CategoryToggles } from "./CategoryToggles";
import { PlacesList } from "./PlacesList";
import { RouteInfoBar } from "./RouteInfoBar";
import { TravelModeSwitch } from "./TravelModeSwitch";
import styles from "./NearbyExplorer.module.css";

/** Leaflet are nevoie de `window`, deci harta se încarcă doar în browser (TRASEU-01). */
const NearbyMap = dynamic(() => import("./NearbyMap").then((module) => module.NearbyMap), {
  ssr: false,
  loading: () => <div className={styles.mapPlaceholder} aria-hidden="true" />,
});

export interface NearbyExplorerProps {
  listingId: number;
  position: [number, number];
  priceLabel: string;
  /** Categoriile care au locuri, în ordinea de afișare. */
  categories: PlaceCategory[];
  hiddenCategories: PlaceCategory[];
  onToggleCategory: (category: PlaceCategory) => void;
  onShowAllCategories: () => void;
  places: CategorizedPlace[];
  selectedPlace: CategorizedPlace | null;
  onSelectPlace: (place: CategorizedPlace) => void;
  mode: TravelMode;
  onModeChange: (mode: TravelMode) => void;
}

/**
 * Harta cu locurile din apropiere și traseul până la locul ales (etapa 2.13): bifele pentru
 * categorii, harta, modul de deplasare, bara cu timpul și lista ordonată după timp.
 * Pe ecran îngust, harta stă deasupra, iar lista pe categorii de sub ea ține loc de listă (TRASEU-08).
 */
export function NearbyExplorer({
  listingId,
  position,
  priceLabel,
  categories,
  hiddenCategories,
  onToggleCategory,
  onShowAllCategories,
  places,
  selectedPlace,
  onSelectPlace,
  mode,
  onModeChange,
}: NearbyExplorerProps) {
  const route = useRoute(listingId, selectedPlace?.id ?? null, mode);

  const visiblePlaces = useMemo(
    () => places.filter((place) => !hiddenCategories.includes(place.category)),
    [places, hiddenCategories],
  );

  const routePoints = useMemo(
    () => (route.data ? decodePolyline(route.data.geometry) : []),
    [route.data],
  );

  return (
    <div className={styles.explorer}>
      <div className={styles.intro}>
        <h3 className={styles.title}>Pe hartă</h3>
        <p className={styles.hint}>
          Apasă pe un loc din listă sau de pe hartă ca să vezi traseul de la locuință.
        </p>
      </div>

      <CategoryToggles
        categories={categories}
        hiddenCategories={hiddenCategories}
        onToggle={onToggleCategory}
        onShowAll={onShowAllCategories}
      />

      <div className={styles.layout}>
        <div className={styles.mapCard}>
          <div className={styles.map}>
            <NearbyMap
              position={position}
              priceLabel={priceLabel}
              places={visiblePlaces}
              selectedPlaceId={selectedPlace?.id ?? null}
              onSelectPlace={onSelectPlace}
              routePoints={routePoints}
            />
          </div>

          <div className={styles.controls}>
            <div className={styles.modeRow}>
              <TravelModeSwitch value={mode} onChange={onModeChange} />
              {!selectedPlace && (
                <p className={styles.modeHint}>Traseul se calculează când alegi un loc.</p>
              )}
            </div>

            {selectedPlace && (
              <RouteInfoBar
                origin={position}
                place={selectedPlace}
                mode={mode}
                route={route.data}
                loading={route.isFetching && !route.data}
                error={route.isError}
                onRetry={() => route.refetch()}
              />
            )}
          </div>
        </div>

        <PlacesList
          places={visiblePlaces}
          selectedPlaceId={selectedPlace?.id ?? null}
          onSelectPlace={onSelectPlace}
        />
      </div>
    </div>
  );
}
