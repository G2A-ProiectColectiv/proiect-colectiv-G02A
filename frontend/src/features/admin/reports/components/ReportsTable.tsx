import Link from "next/link";

import {
  DataTable,
  type DataTableColumn,
} from "@/shared/components/DataTable";

import { formatDate } from "@/features/listings/utils/formatters";

import type {
  ReportReason,
  ReportStatus,
  ReportTargetType,
} from "@/features/reports/types";

import type { AdminReportGroup } from "../types";

import styles from "./ReportsTable.module.css";

export const REPORT_REASON_LABELS: Record<ReportReason, string> = {
  FAKE_OR_MISLEADING: "Conținut fals sau înșelător",
  SUSPECTED_FRAUD: "Suspiciune de fraudă",
  DUPLICATE: "Conținut duplicat",
  OFFENSIVE: "Conținut ofensator",
  PHOTOS_NOT_MATCHING: "Fotografiile nu corespund",
  ALREADY_RENTED_OR_UNAVAILABLE: "Deja închiriat sau indisponibil",
  OTHER: "Alt motiv",
};

export const REPORT_STATUS_LABELS: Record<ReportStatus, string> = {
  NEW: "Nou",
  RESOLVED: "Rezolvat",
  REJECTED: "Respins",
};

export const REPORT_TARGET_LABELS: Record<ReportTargetType, string> = {
  LISTING: "Anunț",
  REQUEST: "Cerere",
};

interface ReportsTableProps {
  reports: AdminReportGroup[];
  busy?: boolean;
}

// Construieste adresa paginii de detalii a raportului.
function getReportDetailsUrl(report: AdminReportGroup): string {
  return `/admin/reports/${report.targetType}/${report.targetId}`;
}

// Afiseaza rapoartele grupate pe elemente.
export function ReportsTable({
                               reports,
                               busy,
                             }: ReportsTableProps) {
  const columns: DataTableColumn<AdminReportGroup>[] = [
    {
      key: "title",
      header: "Element raportat",
      showLabelOnMobile: false,
      render: (report) => (
        <Link
          href={getReportDetailsUrl(report)}
          className={styles.title}
        >
          {report.title}
        </Link>
      ),
    },
    {
      key: "targetType",
      header: "Tip",
      render: (report) =>
        REPORT_TARGET_LABELS[report.targetType],
    },
    {
      key: "openCount",
      header: "Rapoarte deschise",
      render: (report) => (
        <span className={styles.count}>
          {report.openCount}
        </span>
      ),
    },
    {
      key: "topReason",
      header: "Motiv predominant",
      render: (report) => (
        <span className={styles.reason}>
          {REPORT_REASON_LABELS[report.topReason]}
        </span>
      ),
    },
    {
      key: "lastReportAt",
      header: "Ultimul raport",
      render: (report) =>
        formatDate(report.lastReportAt),
    },
    {
      key: "status",
      header: "Status",
      render: (report) => (
        <span
          className={`${styles.status} ${styles[report.status]}`}
        >
          {REPORT_STATUS_LABELS[report.status]}
        </span>
      ),
    },
    {
      key: "actions",
      header: "Acțiuni",
      showLabelOnMobile: false,
      render: (report) => (
        <Link
          href={getReportDetailsUrl(report)}
          className={styles.open}
          aria-label={`Deschide rapoartele pentru ${report.title}`}
        >
          Deschide
        </Link>
      ),
    },
  ];

  return (
    <DataTable
      caption="Rapoartele platformei"
      columns={columns}
      rows={reports}
      getRowKey={(report) =>
        `${report.targetType}-${report.targetId}`
      }
      busy={busy}
    />
  );
}
