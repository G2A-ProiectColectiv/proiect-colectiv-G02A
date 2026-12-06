import type {
  AdminReportGroupDetails,
  ReportedItemStatus,
} from "../types";

import { AdminItemLink } from "./AdminItemLink";
import { REPORT_TARGET_LABELS } from "./ReportsTable";

import styles from "./ReportedItemPreview.module.css";

const ITEM_STATUS_LABELS: Record<ReportedItemStatus, string> = {
  ACTIVE: "Activ",
  RENTED: "Închiriat",
  UNAVAILABLE: "Indisponibil",
  FOUND: "Locuință găsită",
  CLOSED: "Închis",
  BLOCKED: "Blocat",
  DELETED: "Șters",
};

interface ReportedItemPreviewProps {
  group: AdminReportGroupDetails;
}

// Afiseaza informatiile despre elementul raportat.
export function ReportedItemPreview({
                                      group,
                                    }: ReportedItemPreviewProps) {
  const { target, targetType, targetId } = group;

  return (
    <section className={styles.card}>
      <h2 className={styles.heading}>
        Element raportat
      </h2>

      <div className={styles.content}>
        <span className={styles.type}>
          {REPORT_TARGET_LABELS[targetType]}
        </span>

        <h3 className={styles.title}>
          {target.title}
        </h3>

        <p className={styles.identifier}>
          ID: {targetId}
        </p>

        <span
          className={`${styles.status} ${
            target.status === "ACTIVE"
              ? styles.active
              : styles.inactive
          }`}
        >
          {ITEM_STATUS_LABELS[target.status]}
        </span>
      </div>

      {target.status !== "DELETED" && (
        <div className={styles.actions}>
          <AdminItemLink
            targetType={targetType}
            targetId={targetId}
          />
        </div>
      )}
    </section>
  );
}
