"use client";

import { getApiErrorMessage } from "@/shared/api/apiError";
import { useUpdateSavedSearch } from "../hooks/useUpdateSavedSearch";
import type { SavedSearch } from "../types";
import { SavedSearchForm } from "./SavedSearchForm";
import { SearchDialog } from "./SearchDialog";
import styles from "./EditSavedSearchDialog.module.css";

export interface EditSavedSearchDialogProps {
  search: SavedSearch;
  onClose: () => void;
}

/** Redenumește căutarea și schimbă frecvența; filtrele și sortarea rămân cele salvate. */
export function EditSavedSearchDialog({ search, onClose }: EditSavedSearchDialogProps) {
  const update = useUpdateSavedSearch(search.id);

  return (
    <SearchDialog title="Editează căutarea" busy={update.isPending} onClose={onClose}>
      <SavedSearchForm
        initial={{ name: search.name, frequency: search.frequency }}
        loading={update.isPending}
        error={update.error ? getApiErrorMessage(update.error) : undefined}
        summary={
          <p className={styles.hint}>Pentru alte filtre, fă o căutare nouă și salveaz-o separat.</p>
        }
        onCancel={onClose}
        onSubmit={(values) =>
          update.mutate(
            { ...values, filters: search.filters, sort: search.sort },
            { onSuccess: onClose },
          )
        }
      />
    </SearchDialog>
  );
}
