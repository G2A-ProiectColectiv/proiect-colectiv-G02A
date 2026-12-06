"use client";

import { getApiErrorMessage } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { EmptyState } from "@/shared/components/EmptyState";
import { Icon } from "@/shared/components/Icon";
import { Pagination } from "@/shared/components/Pagination";
import { Spinner } from "@/shared/components/Spinner";
import { ResultsCount } from "@/features/search/components/ResultsCount";
import { useUrlFilters } from "@/features/search/hooks/useUrlFilters";
import { RequestsFilters } from "../components/RequestsFilters";
import { RequestsTable } from "../components/RequestsTable";
import { useAdminRequests } from "../hooks/useAdminRequests";
import {
  adminRequestsFiltersSchema,
  DEFAULT_ADMIN_REQUEST_SORT,
} from "../schemas/adminRequestSchemas";
import styles from "./AdminRequestsView.module.css";

const PAGE_SIZE = 10;

export function AdminRequestsView() {
  const { filters, page, setFilters, setPage, resetFilters } = useUrlFilters(
    adminRequestsFiltersSchema,
  );

  const sort = filters.sort ?? DEFAULT_ADMIN_REQUEST_SORT;
  const requests = useAdminRequests({
    title: filters.title,
    owner: filters.owner,
    city: filters.city,
    status: filters.status,
    hasOpenReports: filters.hasOpenReports,
    sort,
    // In URL pagina incepe de la 1, in API de la 0.
    page: page - 1,
    size: PAGE_SIZE,
  });

  function changePage(next: number) {
    setPage(next + 1);
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function changeSort(next: string) {
    setFilters({ sort: next === DEFAULT_ADMIN_REQUEST_SORT ? undefined : next });
  }

  const data = requests.data;
  const hasFilters = Boolean(
    filters.title ||
    filters.owner ||
    filters.city ||
    filters.status ||
    filters.hasOpenReports
  );

  return (
    <main className={styles.page}>
      <div className={styles.header}>
        <h1 className={styles.title}>Cereri</h1>
        {data && <ResultsCount total={data.totalElements} noun={["cerere", "cereri"]} />}
      </div>

      <RequestsFilters filters={filters} onChange={setFilters} onReset={resetFilters} />

      <div className={styles.panel}>
        {requests.isPending && (
          <div className={styles.center}>
            <Spinner size="lg" />
          </div>
        )}

        {requests.isError && (
          <EmptyState
            title="Nu am putut încărca cererile"
            description={getApiErrorMessage(requests.error)}
            icon={<Icon name="alert" size={26} />}
            action={<Button onClick={() => requests.refetch()}>Încearcă din nou</Button>}
          />
        )}

        {data && data.items.length === 0 && (
          <EmptyState
            title={hasFilters ? "Nicio cerere nu se potrivește" : "Nu există cereri"}
            description={
              page > 1
                ? "Pe această pagină nu mai sunt cereri."
                : hasFilters
                  ? "Încearcă să modifici sau să resetezi filtrele."
                  : undefined
            }
            icon={<Icon name="search" size={26} />}
            action={
              page > 1 ? (
                <Button variant="secondary" onClick={() => setPage(1)}>
                  Înapoi la prima pagină
                </Button>
              ) : hasFilters ? (
                <Button variant="secondary" onClick={resetFilters}>
                  Resetează filtrele
                </Button>
              ) : undefined
            }
          />
        )}

        {data && data.items.length > 0 && (
          <>
            <RequestsTable
              requests={data.items}
              sort={sort}
              onSortChange={changeSort}
              busy={requests.isFetching}
            />
            <Pagination
              page={data.page}
              totalPages={data.totalPages}
              onPageChange={changePage}
              ariaLabel="Paginarea cererilor"
            />
          </>
        )}
      </div>
    </main>
  );
}
