"use client";

import { useState } from "react";
import Link from "next/link";
import { useAuth } from "@/features/auth/context/AuthContext";
import { withoutPriceUnlessCurrency } from "@/features/listings/schemas/listingFilterSchema";
import type { ListingSearchFilters } from "@/features/listings/schemas/listingSearchSchema";
import { getApiErrorMessage, getApiErrorStatus } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { Icon } from "@/shared/components/Icon";
import { useCreateSavedSearch } from "../hooks/useCreateSavedSearch";
import { MAX_SAVED_SEARCHES, type SavedSearchFilters } from "../types";
import { describeFilters } from "../utils/describeFilters";
import { SavedSearchForm } from "./SavedSearchForm";
import { SearchDialog } from "./SearchDialog";
import styles from "./SaveSearchButton.module.css";

export interface SaveSearchButtonProps {
  /** Filtrele din URL. */
  filters: ListingSearchFilters;
}

/** Doar chiriașii salvează căutări (CAUT-10). */
export function SaveSearchButton({ filters }: SaveSearchButtonProps) {
  const { user } = useAuth();
  const create = useCreateSavedSearch();
  const [open, setOpen] = useState(false);

  if (user?.role !== "TENANT") return null;

  // `view` e starea paginii, iar `sort` se trimite separat de filtre.
  const { view, sort, amenities, ...rest } = withoutPriceUnlessCurrency(filters);
  void view;
  const saved = {
    ...rest,
    amenities: amenities?.length ? amenities : undefined,
  } as SavedSearchFilters;
  const summary = describeFilters(saved);
  const limitReached = getApiErrorStatus(create.error) === 409;

  function close() {
    setOpen(false);
    create.reset();
  }

  return (
    <>
      <Button variant="secondary" icon={<Icon name="bookmark" />} onClick={() => setOpen(true)}>
        Salvează căutarea
      </Button>

      {open && (
        <SearchDialog
          title={limitReached ? `Ai ${MAX_SAVED_SEARCHES} căutări salvate` : "Salvează căutarea"}
          busy={create.isPending}
          onClose={close}
        >
          {limitReached ? (
            <p className={styles.limit}>
              Ai atins limita. Șterge o căutare din „Căutările mele” ca să poți salva alta.{" "}
              <Link href="/saved-searches">Deschide căutările mele</Link>
            </p>
          ) : (
            <SavedSearchForm
              initial={{ name: summary.slice(0, 3).join(", ").slice(0, 100), frequency: "OFF" }}
              loading={create.isPending}
              error={create.error ? getApiErrorMessage(create.error) : undefined}
              summary={
                <p className={styles.summary}>
                  <strong>Ce se salvează:</strong> {summary.join(" · ") || "toate anunțurile"}
                </p>
              }
              onCancel={close}
              onSubmit={(values) =>
                create.mutate({ ...values, filters: saved, sort }, { onSuccess: close })
              }
            />
          )}
        </SearchDialog>
      )}
    </>
  );
}
