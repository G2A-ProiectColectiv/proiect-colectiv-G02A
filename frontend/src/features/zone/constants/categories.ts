import type { PlaceCategory, TravelMode } from "../types";

export interface CategoryMeta {
  /** Titlul blocului (ex. „Transport în comun”). */
  label: string;
  /** Eticheta scurtă din bife și din lista de pe hartă (ex. „Transport”). */
  shortLabel: string;
  /** Culoarea punctului de pe hartă și a iconiței. */
  color: string;
  /** Fundalul iconiței și al antetului pe telefon. */
  tint: string;
}

/** Ordinea în care apar categoriile, oricare ar fi ordinea din răspuns. */
export const CATEGORY_ORDER: PlaceCategory[] = [
  "TRANSPORT",
  "EDUCATION",
  "SHOPPING",
  "HEALTH",
  "SPORT_LEISURE",
  "CULTURE",
];

const CATEGORY_META: Record<string, CategoryMeta> = {
  TRANSPORT: {
    label: "Transport în comun",
    shortLabel: "Transport",
    color: "#2b3d80",
    tint: "#e4e8f6",
  },
  EDUCATION: {
    label: "Educație",
    shortLabel: "Educație",
    color: "#8a5a00",
    tint: "#fff1cf",
  },
  SHOPPING: {
    label: "Cumpărături",
    shortLabel: "Cumpărături",
    color: "#0d6b66",
    tint: "#e1f0ee",
  },
  HEALTH: {
    label: "Sănătate",
    shortLabel: "Sănătate",
    color: "#1f7a4d",
    tint: "#e2f3e9",
  },
  SPORT_LEISURE: {
    label: "Sport și timp liber",
    shortLabel: "Sport și timp liber",
    color: "#10222b",
    tint: "#e1f0ee",
  },
  CULTURE: {
    label: "Cultură și relaxare",
    shortLabel: "Cultură",
    color: "#6b3fa0",
    tint: "#efe8f7",
  },
};

const FALLBACK_META: CategoryMeta = {
  label: "Alte locuri",
  shortLabel: "Altele",
  color: "#5b6b73",
  tint: "#eef1f1",
};

/** Eticheta și culorile unei categorii; o categorie necunoscută primește valorile generice. */
export function getCategoryMeta(category: PlaceCategory): CategoryMeta {
  return CATEGORY_META[category] ?? FALLBACK_META;
}

/** Sortează după `CATEGORY_ORDER`; categoriile necunoscute vin la final, în ordinea primită. */
export function compareCategories(a: PlaceCategory, b: PlaceCategory): number {
  const rank = (category: PlaceCategory) => {
    const index = CATEGORY_ORDER.indexOf(category);
    return index === -1 ? CATEGORY_ORDER.length : index;
  };
  return rank(a) - rank(b);
}

export interface TravelModeMeta {
  label: string;
  /** Completarea după distanță: „300 m pe jos”. */
  suffix: string;
  /** Valoarea `travelmode` din linkul Google Maps. */
  googleMode: "walking" | "bicycling" | "driving";
}

export const TRAVEL_MODES: TravelMode[] = ["FOOT", "BICYCLE", "CAR"];

export const TRAVEL_MODE_META: Record<TravelMode, TravelModeMeta> = {
  FOOT: { label: "Pe jos", suffix: "pe jos", googleMode: "walking" },
  BICYCLE: { label: "Bicicletă", suffix: "cu bicicleta", googleMode: "bicycling" },
  CAR: { label: "Mașină", suffix: "cu mașina", googleMode: "driving" },
};
