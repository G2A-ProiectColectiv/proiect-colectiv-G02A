"use client";

import { useId, useState } from "react";

import { getApiErrorMessage } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { EmptyState } from "@/shared/components/EmptyState";
import { Icon } from "@/shared/components/Icon";
import { Pagination } from "@/shared/components/Pagination";
import { Spinner } from "@/shared/components/Spinner";

import { ResultsCount } from "@/features/search/components/ResultsCount";

import type {
  VerificationType,
  VerificationStatus,
} from "@/features/verification/types";

import { VerificationsTable } from "../components/VerificationsTable";
import { useAdminVerifications } from "../hooks/useAdminVerifications";

import styles from "./AdminVerificationsView.module.css";

const PAGE_SIZE = 10;

// Afiseaza lista administrativa a cererilor de verificare.
export function AdminVerificationsView() {
  const filterId = useId();

  const [type, setType] =
    useState<VerificationType | "">("");

  const [status, setStatus] =
    useState<VerificationStatus | "">("PENDING");

  const [page, setPage] = useState(0);

  const verifications = useAdminVerifications({
    type: type || undefined,
    status: status || undefined,
    page,
    size: PAGE_SIZE,
  });

  const data = verifications.data;

  const hasFilters = Boolean(type || status);

  // Modifica tipul verificarii si revine la prima pagina.
  function changeType(value: VerificationType | "") {
    setType(value);
    setPage(0);
  }

  // Modifica statusul si revine la prima pagina.
  function changeStatus(value: VerificationStatus | "") {
    setStatus(value);
    setPage(0);
  }

  // Elimina toate filtrele active.
  function resetFilters() {
    setType("");
    setStatus("");
    setPage(0);
  }

  // Schimba pagina si deruleaza catre inceputul listei.
  function changePage(nextPage: number) {
    setPage(nextPage);

    window.scrollTo({
      top: 0,
      behavior: "smooth",
    });
  }

  return (
    <main className={styles.page}>
      <div className={styles.header}>
        <div className={styles.heading}>
          <h1 className={styles.title}>
            Verificări
          </h1>

          <p className={styles.description}>
            Gestionează cererile de verificare a
            identității și a proprietăților.
          </p>
        </div>

        {data && (
          <ResultsCount
            total={data.totalElements}
            noun={["verificare", "verificări"]}
          />
        )}
      </div>

      <section
        className={styles.filters}
        aria-label="Filtrarea verificărilor"
      >
        <div className={styles.field}>
          <label htmlFor={`${filterId}-type`}>
            Tipul verificării
          </label>

          <select
            id={`${filterId}-type`}
            className={styles.select}
            value={type}
            onChange={(event) =>
              changeType(
                event.target.value as
                  VerificationType | "",
              )
            }
          >
            <option value="">Toate tipurile</option>

            <option value="IDENTITY">
              Identitate
            </option>

            <option value="PROPERTY">
              Proprietate
            </option>
          </select>
        </div>

        <div className={styles.field}>
          <label htmlFor={`${filterId}-status`}>
            Status
          </label>

          <select
            id={`${filterId}-status`}
            className={styles.select}
            value={status}
            onChange={(event) =>
              changeStatus(
                event.target.value as
                  VerificationStatus | "",
              )
            }
          >
            <option value="">
              Toate statusurile
            </option>

            <option value="PENDING">
              În așteptare
            </option>

            <option value="APPROVED">
              Aprobată
            </option>

            <option value="REJECTED">
              Respinsă
            </option>

            <option value="REVOKED">
              Retrasă
            </option>
          </select>
        </div>

        <div className={styles.filterActions}>
          <Button
            variant="secondary"
            disabled={!hasFilters}
            onClick={resetFilters}
          >
            Resetează filtrele
          </Button>
        </div>
      </section>

      <div
        className={styles.panel}
        aria-busy={verifications.isFetching}
      >
        {verifications.isPending && (
          <div className={styles.center}>
            <Spinner size="lg" />
          </div>
        )}

        {verifications.isError && (
          <EmptyState
            title="Nu am putut încărca verificările"
            description={getApiErrorMessage(
              verifications.error,
            )}
            icon={<Icon name="alert" size={26} />}
            action={
              <Button
                onClick={() => verifications.refetch()}
              >
                Încearcă din nou
              </Button>
            }
          />
        )}

        {!verifications.isError &&
          verifications.isPlaceholderData && (
            <p
              className={styles.updating}
              role="status"
            >
              Se actualizează rezultatele...
            </p>
          )}

        {!verifications.isError &&
          !verifications.isPlaceholderData &&
          data &&
          data.items.length === 0 && (
            <EmptyState
              title={
                hasFilters
                  ? "Nicio verificare nu se potrivește"
                  : "Nu există cereri de verificare"
              }
              description={
                page > 0
                  ? "Pe această pagină nu mai există verificări."
                  : hasFilters
                    ? "Încearcă să modifici filtrele selectate."
                    : "Cererile proprietarilor vor apărea aici."
              }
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

        {!verifications.isError &&
          !verifications.isPlaceholderData &&
          data &&
          data.items.length > 0 && (
            <>
              <VerificationsTable
                verifications={data.items}
                busy={verifications.isFetching}
              />

              <Pagination
                page={data.page}
                totalPages={data.totalPages}
                onPageChange={changePage}
                ariaLabel="Paginarea verificărilor"
              />
            </>
          )}
      </div>
    </main>
  );
}
