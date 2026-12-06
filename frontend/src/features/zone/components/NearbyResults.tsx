"use client";

import { useMemo, useRef, useState } from "react";
import { compareCategories } from "../constants/categories";
import type { CategorizedPlace, CategoryPlaces, PlaceCategory, TravelMode } from "../types";
import { CategoryBlock } from "./CategoryBlock";
import { NearbyExplorer } from "./NearbyExplorer";
import { SourceNote } from "./SourceNote";
import styles from "./NearbyResults.module.css";

export interface NearbyResultsProps {
  listingId: number;
  position: [number, number];
  priceLabel: string;
  categories: CategoryPlaces[];
}

/**
 * Rezultatele gata calculate: harta cu traseul (2.13), blocurile pe categorii (2.12) și sursa
 * datelor. Locul ales, modul de deplasare și categoriile bifate sunt comune hărții și listelor.
 */
export function NearbyResults({ listingId, position, priceLabel, categories }: NearbyResultsProps) {
  const sortedCategories = useMemo(
    () => [...categories].sort((a, b) => compareCategories(a.category, b.category)),
    [categories],
  );

  /** Categoriile care au cel puțin un loc: doar ele pot fi bifate pe hartă. */
  const mapCategories = useMemo(
    () => sortedCategories.filter((group) => group.places.length > 0).map((group) => group.category),
    [sortedCategories],
  );

  const allPlaces = useMemo<CategorizedPlace[]>(
    () =>
      sortedCategories.flatMap((group) =>
        group.places.map((place) => ({ ...place, category: group.category })),
      ),
    [sortedCategories],
  );

  const [hiddenCategories, setHiddenCategories] = useState<PlaceCategory[]>([]);
  const [selectedPlaceId, setSelectedPlaceId] = useState<number | null>(null);
  const [mode, setMode] = useState<TravelMode>("FOOT");
  const explorerRef = useRef<HTMLDivElement>(null);

  const selectedPlace = allPlaces.find((place) => place.id === selectedPlaceId) ?? null;

  function toggleCategory(category: PlaceCategory) {
    const isHidden = hiddenCategories.includes(category);
    setHiddenCategories(
      isHidden
        ? hiddenCategories.filter((item) => item !== category)
        : [...hiddenCategories, category],
    );
    // Un loc dintr-o categorie ascunsă nu mai este pe hartă, deci nici traseul lui.
    if (!isHidden && selectedPlace?.category === category) setSelectedPlaceId(null);
  }

  function showAllCategories() {
    setHiddenCategories([]);
  }

  function selectPlace(place: CategorizedPlace) {
    setSelectedPlaceId(place.id);
    if (hiddenCategories.includes(place.category)) {
      setHiddenCategories(hiddenCategories.filter((item) => item !== place.category));
    }
  }

  /** Din blocurile de sub hartă: după alegere, harta cu traseul trebuie să fie vizibilă. */
  function selectFromCategory(place: CategorizedPlace) {
    selectPlace(place);
    const explorer = explorerRef.current;
    if (explorer && explorer.getBoundingClientRect().top < 0) {
      explorer.scrollIntoView({ behavior: "smooth", block: "start" });
    }
  }

  return (
    <div className={styles.results}>
      <div ref={explorerRef} className={styles.explorer}>
        <NearbyExplorer
          listingId={listingId}
          position={position}
          priceLabel={priceLabel}
          categories={mapCategories}
          hiddenCategories={hiddenCategories}
          onToggleCategory={toggleCategory}
          onShowAllCategories={showAllCategories}
          places={allPlaces}
          selectedPlace={selectedPlace}
          onSelectPlace={selectPlace}
          mode={mode}
          onModeChange={setMode}
        />
      </div>

      <div className={styles.grid}>
        {sortedCategories.map((group) => (
          <CategoryBlock
            key={group.category}
            group={group}
            selectedPlaceId={selectedPlaceId}
            onSelectPlace={selectFromCategory}
          />
        ))}
      </div>

      <SourceNote />
    </div>
  );
}
