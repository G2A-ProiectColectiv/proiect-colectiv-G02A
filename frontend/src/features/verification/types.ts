// Tipurile de verificare disponibile pentru proprietar.
export type VerificationType =
  | "IDENTITY"
  | "PROPERTY";

// Statusurile unei cereri de verificare.
export type VerificationStatus =
  | "NOT_SUBMITTED"
  | "PENDING"
  | "APPROVED"
  | "REJECTED"
  | "REVOKED";

// Tipurile de documente acceptate pentru verificare.
export type DocumentKind =
  | "ID_FRONT"
  | "ID_BACK"
  | "LAND_REGISTRY";

// Motivele pentru care administratorul poate respinge verificarea.
export type RejectionReason =
  | "ILLEGIBLE"
  | "DIFFERENT_NAME"
  | "DIFFERENT_ADDRESS"
  | "EXPIRED_DOCUMENT"
  | "OTHER";

// Informatiile despre starea unei verificari.
export interface VerificationStatusDto {
  id: number | null;
  type: VerificationType;
  status: VerificationStatus;
  listingId: number | null;
  rejectionReason: RejectionReason | null;
  adminComment: string | null;
  createdAt: string | null;
  decidedAt: string | null;
  expiresAt: string | null;
  nextStep: string | null;
}

// Situatia verificarilor proprietarului.
export interface MyVerification {
  identity: VerificationStatusDto;
  properties: VerificationStatusDto[];
}

// Datele necesare pentru verificarea identitatii.
export interface SubmitIdentityRequest {
  idFront: File;
  idBack: File;
  consent: boolean;
}

// Datele necesare pentru verificarea proprietatii.
export interface SubmitPropertyRequest {
  listingId: number;
  landRegistry: File;
}
