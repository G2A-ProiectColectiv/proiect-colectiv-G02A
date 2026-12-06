// Tipurile de elemente care pot fi raportate.
export type ReportTargetType = "LISTING" | "REQUEST";

// Motivele disponibile pentru raportarea unui element.
export type ReportReason =
  | "FAKE_OR_MISLEADING"
  | "SUSPECTED_FRAUD"
  | "DUPLICATE"
  | "OFFENSIVE"
  | "PHOTOS_NOT_MATCHING"
  | "ALREADY_RENTED_OR_UNAVAILABLE"
  | "OTHER";

// Statusurile unui raport.
export type ReportStatus = "NEW" | "RESOLVED" | "REJECTED";

// Datele transmise catre backend pentru crearea unui raport.
export interface CreateReportRequest {
  targetType: ReportTargetType;
  targetId: number;
  reason: ReportReason;
  comment?: string | null;
}
