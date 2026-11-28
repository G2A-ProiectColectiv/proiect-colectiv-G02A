"use client";

import { useState } from "react";
import { getApiErrorMessage } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { EmptyState } from "@/shared/components/EmptyState";
import { Icon } from "@/shared/components/Icon";
import { Pagination } from "@/shared/components/Pagination";
import { Spinner } from "@/shared/components/Spinner";
import { ResultsCount } from "@/features/search/components/ResultsCount";
import { useUrlFilters } from "@/features/search/hooks/useUrlFilters";
import { DeleteUserDialog } from "../components/DeleteUserDialog";
import { EditUserDialog } from "../components/EditUserDialog";
import { UsersFilters } from "../components/UsersFilters";
import { UsersTable } from "../components/UsersTable";
import { useAdminUsers } from "../hooks/useAdminUsers";
import {
  adminUsersFiltersSchema,
  DEFAULT_ADMIN_USER_SORT,
} from "../schemas/adminUserSchemas";
import type { AdminUserSummary } from "../types";
import styles from "./AdminUsersView.module.css";

const PAGE_SIZE = 10;

export function AdminUsersView() {
  const { filters, page, setFilters, setPage, resetFilters } = useUrlFilters(adminUsersFiltersSchema);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [deleting, setDeleting] = useState<AdminUserSummary | null>(null);

  const sort = filters.sort ?? DEFAULT_ADMIN_USER_SORT;
  const users = useAdminUsers({
    search: filters.search,
    role: filters.role,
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
    setFilters({ sort: next === DEFAULT_ADMIN_USER_SORT ? undefined : next });
  }

  const data = users.data;
  const hasFilters = Boolean(filters.search || filters.role);

  return (
    <main className={styles.page}>
      <div className={styles.header}>
        <h1 className={styles.title}>Utilizatori</h1>
        {data && <ResultsCount total={data.totalElements} noun={["utilizator", "utilizatori"]} />}
      </div>

      <UsersFilters filters={filters} onChange={setFilters} onReset={resetFilters} />

      <div className={styles.panel}>
        {users.isPending && (
          <div className={styles.center}>
            <Spinner size="lg" />
          </div>
        )}

        {users.isError && (
          <EmptyState
            title="Nu am putut încărca utilizatorii"
            description={getApiErrorMessage(users.error)}
            icon={<Icon name="alert" size={26} />}
            action={<Button onClick={() => users.refetch()}>Încearcă din nou</Button>}
          />
        )}

        {data && data.items.length === 0 && (
          <EmptyState
            title={hasFilters ? "Niciun utilizator nu se potrivește" : "Nu există utilizatori"}
            description={
              page > 1
                ? "Pe această pagină nu mai sunt utilizatori."
                : hasFilters
                  ? "Încearcă alt nume, alt email sau alt rol."
                  : undefined
            }
            icon={<Icon name="user" size={26} />}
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
            <UsersTable
              users={data.items}
              sort={sort}
              onSortChange={changeSort}
              onEdit={(user) => setEditingId(user.id)}
              onDelete={setDeleting}
              busy={users.isFetching}
            />
            <Pagination
              page={data.page}
              totalPages={data.totalPages}
              onPageChange={changePage}
              ariaLabel="Paginarea utilizatorilor"
            />
          </>
        )}
      </div>

      <EditUserDialog userId={editingId} onClose={() => setEditingId(null)} />
      <DeleteUserDialog user={deleting} onClose={() => setDeleting(null)} />
    </main>
  );
}
