"use client";

import { useState } from "react";

import { getApiErrorMessage } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { EmptyState } from "@/shared/components/EmptyState";
import { FormField } from "@/shared/components/FormField";
import { Icon } from "@/shared/components/Icon";
import { Pagination } from "@/shared/components/Pagination";
import { Select } from "@/shared/components/Select";
import { Spinner } from "@/shared/components/Spinner";

import { ResultsCount } from "@/features/search/components/ResultsCount";

import type {
  ReportReason,
  ReportStatus,
  ReportTargetType,
} from "@/features/reports/types";

import {
  ReportsTable,
  REPORT_REASON_LABELS,
  REPORT_STATUS_LABELS,
  REPORT_TARGET_LABELS,
} from "../components/ReportsTable";

import { useAdminReportGroups } from "../hooks/useAdminReportGroups";

import styles from "./AdminReportsView.module.css";

const PAGE_SIZE = 10;

// Afiseaza pagina administrativa a rapoartelor.
export function AdminReportsView() {
  const [targetType, setTargetType] =
    useState<ReportTargetType | "">("");

  const [status, setStatus] =
    useState<ReportStatus | "">("");

  const [reason, setReason] =
    useState<ReportReason | "">("");

  const [page, setPage] = useState(0);

  const reports = useAdminReportGroups({
    targetType: targetType || undefined,
    status: status || undefined,
    reason: reason || undefined,
    page,
    size: PAGE_SIZE,
  });

  const data = reports.data;

  const hasFilters = Boolean(
    targetType || status || reason
  );

  // Actualizeaza filtrul de tip si revine la prima pagina.
  function changeTargetType(value: ReportTargetType | "") {
    setTargetType(value);
    setPage(0);
  }

  // Actualizeaza filtrul de status.
  function changeStatus(value: ReportStatus | "") {
    setStatus(value);
    setPage(0);
  }

  // Actualizeaza filtrul de motiv.
  function changeReason(value: ReportReason | "") {
    setReason(value);
    setPage(0);
  }

  // Elimina toate filtrele active.
  function resetFilters() {
    setTargetType("");
    setStatus("");
    setReason("");
    setPage(0);
  }

  // Schimba pagina si deruleaza la inceput.
  function changePage(next: number) {
    setPage(next);
    window.scrollTo({
      top: 0,
      behavior: "smooth",
    });
  }

  return (
    <main className={styles.page}>
      <div className={styles.header}>
        <h1 className={styles.title}>Rapoarte</h1>

        {data && (
          <ResultsCount
            total={data.totalElements}
            noun={[
              "element raportat",
              "elemente raportate",
            ]}
          />
        )}
      </div>

      <p className={styles.description}>
        Gestionează anunțurile și cererile raportate
        de utilizatorii platformei.
      </p>

      <div className={styles.filters}>
        <FormField
          label="Tipul elementului"
          htmlFor="reports-type"
        >
          <Select
            id="reports-type"
            value={targetType}
            onChange={(event) =>
              changeTargetType(
                event.target.value as ReportTargetType | ""
              )
            }
          >
            <option value="">Toate tipurile</option>

            {Object.entries(REPORT_TARGET_LABELS).map(
              ([value, label]) => (
                <option key={value} value={value}>
                  {label}
                </option>
              )
            )}
          </Select>
        </FormField>

        <FormField
          label="Status"
          htmlFor="reports-status"
        >
          <Select
            id="reports-status"
            value={status}
            onChange={(event) =>
              changeStatus(
                event.target.value as ReportStatus | ""
              )
            }
          >
            <option value="">Toate statusurile</option>

            {Object.entries(REPORT_STATUS_LABELS).map(
              ([value, label]) => (
                <option key={value} value={value}>
                  {label}
                </option>
              )
            )}
          </Select>
        </FormField>

        <FormField
          label="Motiv"
          htmlFor="reports-reason"
        >
          <Select
            id="reports-reason"
            value={reason}
            onChange={(event) =>
              changeReason(
                event.target.value as ReportReason | ""
              )
            }
          >
            <option value="">Toate motivele</option>

            {Object.entries(REPORT_REASON_LABELS).map(
              ([value, label]) => (
                <option key={value} value={value}>
                  {label}
                </option>
              )
            )}
          </Select>
        </FormField>

        {hasFilters && (
          <Button
            variant="text"
            size="sm"
            className={styles.reset}
            onClick={resetFilters}
          >
            Resetează filtrele
          </Button>
        )}
      </div>

      <div className={styles.panel}>
        {reports.isPending && (
          <div className={styles.center}>
            <Spinner size="lg" />
          </div>
        )}

        {reports.isError && (
          <EmptyState
            title="Nu am putut încărca rapoartele"
            description={getApiErrorMessage(reports.error)}
            icon={<Icon name="alert" size={26} />}
            action={
              <Button onClick={() => reports.refetch()}>
                Încearcă din nou
              </Button>
            }
          />
        )}

        {!reports.isError &&
          data &&
          data.items.length === 0 && (
            <EmptyState
              title={
                hasFilters
                  ? "Niciun raport nu se potrivește"
                  : "Nu există rapoarte"
              }
              description={
                page > 0
                  ? "Pe această pagină nu mai sunt rapoarte."
                  : hasFilters
                    ? "Încearcă alte criterii de filtrare."
                    : "Momentan nu există elemente raportate."
              }
              icon={<Icon name="alert" size={26} />}
              action={
                page > 0 ? (
                  <Button
                    variant="secondary"
                    onClick={() => changePage(0)}
                  >
                    Înapoi la prima pagină
                  </Button>
                ) : hasFilters ? (
                  <Button
                    variant="secondary"
                    onClick={resetFilters}
                  >
                    Resetează filtrele
                  </Button>
                ) : undefined
              }
            />
          )}

        {!reports.isError &&
          data &&
          data.items.length > 0 && (
            <>
              <ReportsTable
                reports={data.items}
                busy={reports.isFetching}
              />

              <Pagination
                page={data.page}
                totalPages={data.totalPages}
                onPageChange={changePage}
                ariaLabel="Paginarea rapoartelor"
              />
            </>
          )}
      </div>
    </main>
  );
}
