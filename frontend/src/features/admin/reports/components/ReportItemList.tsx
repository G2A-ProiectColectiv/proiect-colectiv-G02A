import { formatDate } from "@/features/listings/utils/formatters";

import {
  REPORT_REASON_LABELS,
  REPORT_STATUS_LABELS,
} from "./ReportsTable";

import type { ReportItem } from "../types";

import styles from "./ReportItemList.module.css";

interface ReportItemListProps {
  reports: ReportItem[];
}

// Afiseaza lista rapoartelor fara identitatea raportorilor.
export function ReportItemList({
                                 reports,
                               }: ReportItemListProps) {
  return (
    <section className={styles.section}>
      <h2 className={styles.title}>
        Rapoarte individuale ({reports.length})
      </h2>

      {reports.length === 0 ? (
        <p className={styles.empty}>
          Nu există rapoarte pentru acest element.
        </p>
      ) : (
        <ul className={styles.list}>
          {reports.map((report, index) => (
            <li
              key={`${report.createdAt}-${index}`}
              className={styles.item}
            >
              <div className={styles.header}>
                <h3 className={styles.reason}>
                  {REPORT_REASON_LABELS[report.reason]}
                </h3>

                <span
                  className={`${styles.status} ${
                    styles[report.status]
                  }`}
                >
                  {REPORT_STATUS_LABELS[report.status]}
                </span>
              </div>

              <time
                className={styles.date}
                dateTime={report.createdAt}
              >
                {formatDate(report.createdAt)}
              </time>

              <p className={styles.comment}>
                {report.comment?.trim() ||
                  "Nu a fost adăugat niciun comentariu."}
              </p>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
