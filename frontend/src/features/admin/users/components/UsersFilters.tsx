"use client";

import { useState } from "react";
import { Button } from "@/shared/components/Button";
import { FormField } from "@/shared/components/FormField";
import { Select } from "@/shared/components/Select";
import { SearchInput } from "@/shared/components/SearchInput";
import { SortSelect } from "@/features/search/components/SortSelect";
import {
  ADMIN_USER_SORT_OPTIONS,
  type AdminUsersFilters,
} from "../schemas/adminUserSchemas";
import type { AdminUserRole } from "../types";
import styles from "./UsersFilters.module.css";

export interface UsersFiltersProps {
  filters: AdminUsersFilters;
  onChange: (patch: AdminUsersFilters) => void;
  onReset: () => void;
}

const SORT_OPTIONS = ADMIN_USER_SORT_OPTIONS.map(({ value, label }) => ({ value, label }));

/** Cautare dupa nume sau email (cu debounce), filtru pe rol si sortare. Starea ramane in URL. */
export function UsersFilters({ filters, onChange, onReset }: UsersFiltersProps) {
  // Schimbarea cheii remonteaza campul de cautare, deci "Reseteaza" il goleste.
  const [resetCount, setResetCount] = useState(0);
  const hasFilters = Boolean(filters.search || filters.role || filters.sort);

  function reset() {
    setResetCount((count) => count + 1);
    onReset();
  }

  return (
    <div className={styles.filters}>
      <div className={styles.search}>
        <SearchInput
          key={resetCount}
          id="users-search"
          label="Caută"
          placeholder="Nume sau email"
          defaultValue={filters.search}
          onSearch={(search) => onChange({ search: search || undefined })}
        />
      </div>

      <FormField label="Rol" htmlFor="users-role" className={styles.role}>
        <Select
          id="users-role"
          value={filters.role ?? ""}
          onChange={(event) =>
            onChange({ role: (event.target.value || undefined) as AdminUserRole | undefined })
          }
        >
          <option value="">Toți utilizatorii</option>
          <option value="TENANT">Chiriași</option>
          <option value="LANDLORD">Proprietari</option>
        </Select>
      </FormField>

      {/* Pe ecran larg se sorteaza din antetul tabelului; pe telefon antetul dispare, deci apare lista. */}
      <div className={styles.sort}>
        <SortSelect
          id="users-sort"
          options={SORT_OPTIONS}
          value={filters.sort}
          onChange={(sort) => onChange({ sort })}
        />
      </div>

      {hasFilters && (
        <Button variant="text" size="sm" className={styles.reset} onClick={reset}>
          Resetează filtrele
        </Button>
      )}
    </div>
  );
}
