"use client";

import { useState } from "react";
import { Button } from "@/shared/components/Button";
import { FormField } from "@/shared/components/FormField";
import { Select } from "@/shared/components/Select";
import { SearchInput } from "@/shared/components/SearchInput";
import { REQUEST_STATUS_LABELS } from "@/features/rentalRequests/constants/requestStatuses";
import { SortSelect } from "@/features/search/components/SortSelect";
import {
  ADMIN_REQUEST_SORT_OPTIONS,
  ADMIN_REQUEST_STATUSES,
  type AdminRequestsFilters,
} from "../schemas/adminRequestSchemas";
import type { AdminRequestStatus } from "../types";
import styles from "./RequestsFilters.module.css";

export interface RequestsFiltersProps {
  filters: AdminRequestsFilters;
  onChange: (patch: AdminRequestsFilters) => void;
  onReset: () => void;
}

const SORT_OPTIONS = ADMIN_REQUEST_SORT_OPTIONS.map(({ value, label }) => ({ value, label }));

/** Cautare dupa titlu, chirias si oras (cu debounce), filtru pe status si sortare. Starea ramane in URL. */
export function RequestsFilters({ filters, onChange, onReset }: RequestsFiltersProps) {
  // Schimbarea cheii remonteaza campurile de cautare, deci "Reseteaza" le goleste.
  const [resetCount, setResetCount] = useState(0);
  const hasFilters = Boolean(
    filters.title ||
    filters.owner ||
    filters.city ||
    filters.status ||
    filters.sort ||
    filters.hasOpenReports,
  );

  function reset() {
    setResetCount((count) => count + 1);
    onReset();
  }

  return (
    <div className={styles.filters}>
      <SearchInput
        key={`title-${resetCount}`}
        id="requests-title"
        label="Titlu"
        placeholder="Caută după titlu"
        defaultValue={filters.title}
        onSearch={(title) => onChange({ title: title || undefined })}
      />
      <SearchInput
        key={`owner-${resetCount}`}
        id="requests-tenant"
        label="Chiriaș"
        placeholder="Nume sau email"
        defaultValue={filters.owner}
        onSearch={(owner) => onChange({ owner: owner || undefined })}
      />
      <SearchInput
        key={`city-${resetCount}`}
        id="requests-city"
        label="Oraș"
        placeholder="Caută după oraș"
        defaultValue={filters.city}
        onSearch={(city) => onChange({ city: city || undefined })}
      />

      <FormField label="Status" htmlFor="requests-status">
        <Select
          id="requests-status"
          value={filters.status ?? ""}
          onChange={(event) =>
            onChange({
              status: (event.target.value || undefined) as AdminRequestStatus | undefined,
            })
          }
        >
          <option value="">Toate statusurile</option>
          {ADMIN_REQUEST_STATUSES.map((status) => (
            <option key={status} value={status}>
              {REQUEST_STATUS_LABELS[status]}
            </option>
          ))}
        </Select>
      </FormField>

      <label className={styles.reportFilter}>
        <input
          type="checkbox"
          checked={filters.hasOpenReports === true}
          onChange={(event) =>
            onChange({
              hasOpenReports: event.target.checked
                ? true
                : undefined,
            })
          }
        />

        <span>
    Doar cereri cu rapoarte deschise
  </span>
      </label>

      {/* Pe ecran larg se sorteaza din antetul tabelului; pe telefon antetul dispare, deci apare lista. */}
      <div className={styles.sort}>
        <SortSelect
          id="requests-sort"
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
