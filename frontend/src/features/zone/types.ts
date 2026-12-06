/** Starea calculului facilităților din jurul anunțului (ZONA-06). */
export type NearbyStatus = "COMPUTING" | "READY" | "UNAVAILABLE";

/**
 * Categoriile cunoscute de frontend. Backendul le citește din `place-categories.json`, deci pot
 * apărea și categorii noi: acestea se afișează cu o iconiță și o etichetă generice.
 */
export type KnownPlaceCategory =
  | "TRANSPORT"
  | "EDUCATION"
  | "SHOPPING"
  | "HEALTH"
  | "SPORT_LEISURE"
  | "CULTURE";

export type PlaceCategory = KnownPlaceCategory | (string & {});

/** `NearbyPlaceDto` */
export interface NearbyPlace {
  id: number;
  name: string;
  /** Subtipul locului, deja tradus (ex. „Stație de metrou”, „Supermarket”). */
  type: string;
  latitude: number;
  longitude: number;
  /** Distanța pe jos, în metri. */
  walkM: number;
  /** Timpul pe jos, în secunde. */
  walkS: number;
}

/** `CategoryPlacesDto`: cele mai apropiate 3 locuri dintr-o categorie. */
export interface CategoryPlaces {
  category: PlaceCategory;
  /** Raza de căutare a categoriei, în metri. */
  radiusM: number;
  places: NearbyPlace[];
}

/** `NearbyPlacesDto`, răspunsul lui `GET /api/listings/{id}/nearby`. */
export interface NearbyPlaces {
  status: NearbyStatus;
  /** Momentul ultimului calcul reușit. */
  computedAt: string | null;
  /** Momentul ultimei încercări (folosit când statusul este `UNAVAILABLE`). */
  lastAttemptAt: string | null;
  categories: CategoryPlaces[];
}

/** Modul de deplasare pentru traseu (TRASEU-05). */
export type TravelMode = "FOOT" | "BICYCLE" | "CAR";

/** Răspunsul lui `GET /api/listings/{id}/routes?placeId=&mode=`. */
export interface RouteResult {
  mode: TravelMode;
  distanceM: number;
  durationS: number;
  /** Polilinie codificată (Google encoded polyline, precizie 5). */
  geometry: string;
}

/** Un loc împreună cu categoria lui, pentru hartă și pentru lista ordonată după timp. */
export interface CategorizedPlace extends NearbyPlace {
  category: PlaceCategory;
}
