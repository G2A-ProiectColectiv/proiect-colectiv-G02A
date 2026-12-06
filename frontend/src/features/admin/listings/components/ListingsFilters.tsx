"use client";

import { useState } from "react";
import { Button } from "@/shared/components/Button";
import { FormField } from "@/shared/components/FormField";
import { Select } from "@/shared/components/Select";
import { SearchInput } from "@/shared/components/SearchInput";
import { LISTING_STATUS_LABELS } from "@/features/listings/constants/listingStatuses";
import { SortSelect } from "@/features/search/components/SortSelect";
import {
  ADMIN_LISTING_SORT_OPTIONS,
  ADMIN_LISTING_STATUSES,
  type AdminListingsFilters,
} from "../schemas/moderationSchemas";
import type { AdminListingStatus } from "../types";
import styles from "./ListingsFilters.module.css";

export interface ListingsFiltersProps {
  filters: AdminListingsFilters;
  onChange: (patch: AdminListingsFilters) => void;
  onReset: () => void;
}

const SORT_OPTIONS = ADMIN_LISTING_SORT_OPTIONS.map(({ value, label }) => ({ value, label }));

/** Cautare dupa titlu, proprietar si oras (cu debounce), filtru pe status si sortare. Starea ramane in URL. */
export function ListingsFilters({ filters, onChange, onReset }: ListingsFiltersProps) {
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
        id="listings-title"
        label="Titlu"
        placeholder="Caută după titlu"
        defaultValue={filters.title}
        onSearch={(title) => onChange({ title: title || undefined })}
      />
      <SearchInput
        key={`owner-${resetCount}`}
        id="listings-owner"
        label="Proprietar"
        placeholder="Nume sau email"
        defaultValue={filters.owner}
        onSearch={(owner) => onChange({ owner: owner || undefined })}
      />
      <SearchInput
        key={`city-${resetCount}`}
        id="listings-city"
        label="Oraș"
        placeholder="Caută după oraș"
        defaultValue={filters.city}
        onSearch={(city) => onChange({ city: city || undefined })}
      />

      <FormField label="Status" htmlFor="listings-status">
        <Select
          id="listings-status"
          value={filters.status ?? ""}
          onChange={(event) =>
            onChange({
              status: (event.target.value || undefined) as AdminListingStatus | undefined,
            } as AdminListingsFilters)
          }
        >
          <option value="">Toate statusurile</option>
          {ADMIN_LISTING_STATUSES.map((status) => (
            <option key={status} value={status}>
              {LISTING_STATUS_LABELS[status]}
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
    Doar anunțuri cu rapoarte deschise
  </span>
      </label>

      {/* Pe ecran larg se sorteaza din antetul tabelului; pe telefon antetul dispare, deci apare lista. */}
      <div className={styles.sort}>
        <SortSelect
          id="listings-sort"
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
