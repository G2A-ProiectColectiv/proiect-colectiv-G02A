import type {
  ReportTargetType,
  ReportReason,
  ReportStatus,
} from "@/features/reports/types";

// Un rand din tabelul rapoartelor grupate.
export interface AdminReportGroup {
  targetType: ReportTargetType;
  targetId: number;
  title: string;
  openCount: number;
  topReason: ReportReason;
  lastReportAt: string;
  status: ReportStatus;
}

// Un raport individual, fara datele raportorului.
export interface ReportItem {
  reason: ReportReason;
  comment: string | null;
  createdAt: string;
  status: ReportStatus;
}

export type ReportedItemStatus =
  | "ACTIVE"
  | "RENTED"
  | "UNAVAILABLE"
  | "FOUND"
  | "CLOSED"
  | "BLOCKED"
  | "DELETED";

// Informatiile despre elementul raportat.
export interface ReportedItem {
  id: number;
  title: string;
  status: ReportedItemStatus;
}

// Detaliile unui grup de rapoarte.
export interface AdminReportGroupDetails {
  targetType: ReportTargetType;
  targetId: number;
  target: ReportedItem;
  reports: ReportItem[];
}

// Parametrii pentru filtrarea si paginarea rapoartelor.
export interface AdminReportGroupsParams {
  targetType?: ReportTargetType;
  status?: ReportStatus;
  reason?: ReportReason;
  page: number;
  size: number;
}

// Statusurile permise la inchiderea rapoartelor.
export type CloseReportStatus = "RESOLVED" | "REJECTED";

// Datele transmise pentru inchiderea rapoartelor.
export interface CloseReportRequest {
  status: CloseReportStatus;
  adminNote?: string | null;
}
