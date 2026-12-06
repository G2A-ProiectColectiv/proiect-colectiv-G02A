import type {
  VerificationType,
  VerificationStatus,
  DocumentKind,
  RejectionReason,
} from "@/features/verification/types";

// Actiunile care pot aparea in istoricul verificarii.
export type AuditAction =
  | "SUBMITTED"
  | "DOCUMENT_VIEWED"
  | "APPROVED"
  | "REJECTED"
  | "REVOKED"
  | "AUTO_REVOKED"
  | "EXPIRED"
  | "DOCUMENTS_DELETED";

// Informatiile despre proprietarul care solicita verificarea.
export interface VerificationApplicant {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
}

// Informatiile despre anunt necesare pentru comparatie.
export interface VerificationListing {
  id: number;
  title: string;
  address: string;
  city: string;
  propertyType: string;
}

// Informatiile despre un document incarcat.
export interface VerificationDocument {
  id: number;
  kind: DocumentKind;
  contentType: string;
  expiresAt: string | null;
}

// O actiune din istoricul verificarii.
export interface VerificationAuditEntry {
  id: number;
  actorId: number | null;
  action: AuditAction;
  createdAt: string;
}

// Un rand din tabelul cererilor de verificare.
export interface AdminVerificationSummary {
  id: number;
  type: VerificationType;
  status: VerificationStatus;
  applicant: VerificationApplicant;
  listingId: number | null;
  listingTitle: string | null;
  createdAt: string;
}

// Informatiile complete despre o cerere de verificare.
export interface AdminVerificationDetails
  extends AdminVerificationSummary {
  listing: VerificationListing | null;
  documents: VerificationDocument[];
  auditEntries: VerificationAuditEntry[];
  rejectionReason: RejectionReason | null;
  adminComment: string | null;
  consentGivenAt: string | null;
  decidedBy: number | null;
  decidedAt: string | null;
  expiresAt: string | null;
  cadastralNumber: string | null;
}

// Parametrii pentru filtrarea si paginarea verificarilor.
export interface AdminVerificationsParams {
  type?: VerificationType;
  status?: VerificationStatus;
  page: number;
  size: number;
}

// Datele trimise pentru aprobarea unei verificari.
export interface ApproveVerificationRequest {
  cadastralNumber?: string;
}

// Datele trimise pentru respingerea unei verificari.
export interface RejectVerificationRequest {
  reason: RejectionReason;
  comment: string;
}

// Datele trimise pentru retragerea unei verificari.
export interface RevokeVerificationRequest {
  comment: string;
}
