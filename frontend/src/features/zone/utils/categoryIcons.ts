import type { PlaceCategory, TravelMode } from "../types";

/**
 * Formele iconițelor (atributul `d` al elementelor `path`, pe o grilă de 24 × 24, cu contur).
 * Se desenează cu `ZoneIcon`. O categorie nouă din backend primește iconița generică.
 */
const CATEGORY_ICON_PATHS: Record<string, string[]> = {
  // Autobuz
  TRANSPORT: [
    "M6 4h12a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
    "M4 11h16",
    "M8 15h.01M16 15h.01",
    "M7 18v2M17 18v2",
  ],
  // Toc de absolvent
  EDUCATION: ["m2 9 10-5 10 5-10 5z", "M6 11v5c0 1.5 2.7 3 6 3s6-1.5 6-3v-5", "M22 9v6"],
  // Sacoșă
  SHOPPING: ["M5 8h14l-1 12H6z", "M9 8V6a3 3 0 0 1 6 0v2"],
  // Cruce
  HEALTH: ["M12 5v14M5 12h14"],
  // Copac
  SPORT_LEISURE: [
    "M12 3a5 5 0 0 1 5 5 4 4 0 0 1-1 7H8a4 4 0 0 1-1-7 5 5 0 0 1 5-5z",
    "M12 15v6",
  ],
  // Mască de teatru
  CULTURE: [
    "M5 4h14v7a7 7 0 0 1-14 0z",
    "M9 9h.01M15 9h.01",
    "M9.5 13.5a3.5 3.5 0 0 0 5 0",
  ],
};

/** Pin cu punct, pentru categoriile necunoscute. */
const FALLBACK_ICON_PATHS = [
  "M12 21s-7-6.2-7-11a7 7 0 0 1 14 0c0 4.8-7 11-7 11z",
  "M12 10h.01",
];

const TRAVEL_MODE_ICON_PATHS: Record<TravelMode, string[]> = {
  // Om care merge
  FOOT: ["M13 4.5h.01", "M10 21l2-6 3 3v3", "M8 12l3-4 3 2 2 3", "M12 15l-1-6"],
  // Bicicletă
  BICYCLE: [
    "M5.5 17.5m-3.5 0a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0-7 0",
    "M18.5 17.5m-3.5 0a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0-7 0",
    "M5.5 17.5 9 10h6l3.5 7.5",
    "M12 17.5 9 10M8 7h3",
  ],
  // Mașină
  CAR: [
    "M5 11l1.6-4.2A2 2 0 0 1 8.5 5.5h7a2 2 0 0 1 1.9 1.3L19 11",
    "M4 11h16v5a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1z",
    "M7.5 14h.01M16.5 14h.01",
    "M6 17v2M18 17v2",
  ],
};

export function getCategoryIconPaths(category: PlaceCategory): string[] {
  return CATEGORY_ICON_PATHS[category] ?? FALLBACK_ICON_PATHS;
}

export function getTravelModeIconPaths(mode: TravelMode): string[] {
  return TRAVEL_MODE_ICON_PATHS[mode];
}
