"use client";

import { getApiErrorMessage } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { EmptyState } from "@/shared/components/EmptyState";
import { Icon } from "@/shared/components/Icon";
import { Pagination } from "@/shared/components/Pagination";
import { Spinner } from "@/shared/components/Spinner";
import { ResultsCount } from "@/features/search/components/ResultsCount";
import { useUrlFilters } from "@/features/search/hooks/useUrlFilters";
import { ListingsFilters } from "../components/ListingsFilters";
import { ListingsTable } from "../components/ListingsTable";
import { useAdminListings } from "../hooks/useAdminListings";
import {
  adminListingsFiltersSchema,
  DEFAULT_ADMIN_LISTING_SORT,
} from "../schemas/moderationSchemas";
import styles from "./AdminListingsView.module.css";

const PAGE_SIZE = 10;

export function AdminListingsView() {
  const { filters, page, setFilters, setPage, resetFilters } = useUrlFilters(
    adminListingsFiltersSchema,
  );

  const sort = filters.sort ?? DEFAULT_ADMIN_LISTING_SORT;
  const listings = useAdminListings({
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
    setFilters({ sort: next === DEFAULT_ADMIN_LISTING_SORT ? undefined : next });
  }

  const data = listings.data;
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
        <h1 className={styles.title}>Anunțuri</h1>
        {data && <ResultsCount total={data.totalElements} noun={["anunț", "anunțuri"]} />}
      </div>

      <ListingsFilters filters={filters} onChange={setFilters} onReset={resetFilters} />

      <div className={styles.panel}>
        {listings.isPending && (
          <div className={styles.center}>
            <Spinner size="lg" />
          </div>
        )}

        {listings.isError && (
          <EmptyState
            title="Nu am putut încărca anunțurile"
            description={getApiErrorMessage(listings.error)}
            icon={<Icon name="alert" size={26} />}
            action={<Button onClick={() => listings.refetch()}>Încearcă din nou</Button>}
          />
        )}

        {data && data.items.length === 0 && (
          <EmptyState
            title={hasFilters ? "Niciun anunț nu se potrivește" : "Nu există anunțuri"}
            description={
              page > 1
                ? "Pe această pagină nu mai sunt anunțuri."
                : hasFilters
                  ? "Încearcă să modifici sau să resetezi filtrele."
                  : undefined
            }
            icon={<Icon name="home" size={26} />}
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
            <ListingsTable
              listings={data.items}
              sort={sort}
              onSortChange={changeSort}
              busy={listings.isFetching}
            />
            <Pagination
              page={data.page}
              totalPages={data.totalPages}
              onPageChange={changePage}
              ariaLabel="Paginarea anunțurilor"
            />
          </>
        )}
      </div>
    </main>
  );
}
