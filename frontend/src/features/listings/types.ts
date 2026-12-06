/*
 * Tipurile DTO-urilor din backend (vezi `docs/md_files/api-endpoints.md`, secțiunea 5).
 * Enumurile sunt aceleași ca în schema bazei de date.
 */

import type { BlockReason } from "@/shared/types/moderation";
import type { VerificationStatus } from "@/features/verification/types";

export type PropertyType = "APARTMENT" | "STUDIO" | "ROOM" | "HOUSE" | "OTHER";

export type Amenity =
  | "FURNISHED"
  | "PARKING"
  | "BALCONY"
  | "AIR_CONDITIONING"
  | "WASHING_MACHINE"
  | "PETS_ALLOWED"
  | "INTERNET";

export type Currency = "RON" | "EUR";

/** `BLOCKED` il pune doar adminul (PADM-08); proprietarul nu il poate alege. */
export type ListingStatus = "ACTIVE" | "RENTED" | "UNAVAILABLE" | "BLOCKED" | "DELETED";

/** Statusurile care se pot alege la `PATCH /api/listings/{id}/status` (și care apar ca tab-uri). */
export type ListingStatusChoice = Exclude<ListingStatus, "BLOCKED" | "DELETED">;

/** `ListingImageDto`. `url` este calea relativă (`listings/12/a1b2c3.jpg`); se afișează cu `imageUrl()`. */
export interface ListingImage {
  id: number;
  url: string;
  primary: boolean;
  position: number;
}

/** `ListingDto`: tot anunțul, cu coordonatele extrase de server și pozele. */
export interface Listing {
  id: number;
  title: string;
  description: string;
  type: PropertyType;
  price: number;
  currency: Currency;
  rooms: number;
  bathrooms: number;
  areaSqm: number;
  address: string;
  city: string;
  amenities: Amenity[];
  /** Dată ISO, de exemplu `2026-12-01`. */
  availableFrom: string;
  googleMapsUrl: string | null;
  latitude: number;
  longitude: number;
  status: ListingStatus;
  images: ListingImage[];
  createdAt: string;
  updatedAt: string;
  /** Motivul blocarii; proprietarul si adminul il vad (PADM-10). */
  blockReason?: BlockReason | null;
  blockComment?: string | null;
}

/** Proprietarul din pagina publică. `phone` e `null` pentru vizitatorii neautentificați (DET-03). */
export interface ListingOwner {
  id: number;
  firstName: string;
  lastName: string;
  avatarUrl: string | null;
  phone: string | null;
  identityVerified?: boolean;
}

/** `ListingDetailsDto`: pagina publică a unui anunț. */
export interface ListingDetails extends Listing {
  owner: ListingOwner;
  verification?: VerificationBadge | null;
}

/** `ListingSummaryDto`, din lista „Anunțurile mele". Câmpurile marcate `?` se afișează doar dacă backendul le trimite. */
export interface ListingSummary {
  id: number;
  title: string;
  price: number;
  currency: Currency;
  status: ListingStatus;
  /** `true` cand anuntul e blocat de administrator (PADM-10). */
  blocked?: boolean;
  blockReason?: BlockReason | null;
  blockComment?: string | null;
  /** Calea relativă a pozei principale, sau `null` dacă anunțul nu are poze. */
  primaryImage: string | null;
  createdAt: string;
  type?: PropertyType;
  rooms?: number;
  bathrooms?: number;
  areaSqm?: number;
  city?: string;
  availableFrom?: string;
  /** Anuntul are identitatea si proprietatea verificate. */
  verified?: boolean;

  /** Starea verificarii afisata proprietarului. */
  verification?: VerificationBadge | null;
}

/** Corpul cererilor `POST /api/listings` și `PUT /api/listings/{id}`. Nu conține coordonate: le extrage serverul. */
export interface ListingRequest {
  title: string;
  description: string;
  type: PropertyType;
  price: number;
  currency: Currency;
  rooms: number;
  bathrooms: number;
  areaSqm: number;
  address: string;
  city: string;
  amenities: Amenity[];
  availableFrom: string;
  googleMapsUrl: string;
}

export interface MyListingsParams {
  status?: ListingStatusChoice;
  /** Numărătoarea începe de la 0. */
  page?: number;
  size?: number;
}

/** Parametrii trimiși la `GET /api/listings` (căutarea publică). `page` începe de la 0. */
export interface ListingSearchParams {
  /** Obligatorie pentru `minPrice`, `maxPrice` și sortarea după preț (CAUT-17, CAUT-18). */
  currency?: Currency;
  minPrice?: number;
  maxPrice?: number;
  type?: PropertyType;
  minRooms?: number;
  minBathrooms?: number;
  minArea?: number;
  maxArea?: number;
  city?: string;
  /** Dotările separate prin virgulă; anunțul trebuie să le aibă pe toate. */
  amenities?: string;
  /** Dată ISO (`2026-12-01`). */
  availableBy?: string;
  /** Returneaza doar anunturile verificate. */
  verifiedOnly?: boolean;
  /** `câmp,asc|desc`, ex. `price,asc`. */
  sort?: string;
  page?: number;
  size?: number;
}

/** `ListingMapMarkerDto` de la `GET /api/listings/map`. */
export interface ListingMapMarker {
  id: number;
  title: string;
  price: number;
  currency: Currency;
  primaryImage: string | null;
  latitude: number;
  longitude: number;
}

export const MAX_LISTING_IMAGES = 10;

/** Informatii despre verificarea identitatii si a proprietatii. */
export interface VerificationBadge {
  identityVerified: boolean;
  propertyVerified: boolean;
  status?: VerificationStatus;
  message?: string | null;
  revocationReason?: string | null;
  nextStep?: string | null;
}
