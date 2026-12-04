"use client";

import { useState } from "react";
import Link from "next/link";
import { formatDate } from "@/features/listings/utils/formatters";
import { Button } from "@/shared/components/Button";
import { ConfirmDialog } from "@/shared/components/ConfirmDialog";
import { Icon } from "@/shared/components/Icon";
import { useChangeAlertFrequency } from "../hooks/useChangeAlertFrequency";
import { useDeleteSavedSearch } from "../hooks/useDeleteSavedSearch";
import { useMarkSearchSeen } from "../hooks/useMarkSearchSeen";
import type { AlertFrequency, SavedSearch } from "../types";
import { buildSearchUrl } from "../utils/buildSearchUrl";
import { describeFilters } from "../utils/describeFilters";
import { EditSavedSearchDialog } from "./EditSavedSearchDialog";
import { FrequencySelect } from "./FrequencySelect";
import styles from "./SavedSearchCard.module.css";

export function SavedSearchCard({ search }: { search: SavedSearch }) {
  const frequency = useChangeAlertFrequency(search.id);
  const remove = useDeleteSavedSearch();
  const seen = useMarkSearchSeen();
  const [editing, setEditing] = useState(false);
  const [confirming, setConfirming] = useState(false);
  const chips = describeFilters(search.filters);
  const selectId = `frequency-${search.id}`;
  const current = frequency.isPending ? frequency.variables : search.frequency;
  const alertsOn = current !== "OFF";
  // La repornire revine frecvența de dinainte de oprire (cât pagina e deschisă).
  const [lastFrequency, setLastFrequency] = useState<AlertFrequency>("DAILY");

  function toggleAlerts() {
    if (alertsOn) setLastFrequency(current);
    frequency.mutate(alertsOn ? "OFF" : lastFrequency);
  }

  return (
    <article className={styles.card}>
      <header className={styles.header}>
        <div className={styles.heading}>
          <div className={styles.titleRow}>
            <h2 className={styles.name}>{search.name}</h2>
            {search.newMatches > 0 && (
              <span className={styles.badge}>
                {search.newMatches === 1 ? "1 anunț nou" : `${search.newMatches} anunțuri noi`}
              </span>
            )}
          </div>
          <p className={styles.date}>Salvată pe {formatDate(search.createdAt)}</p>
        </div>

        <Link
          href={buildSearchUrl(search)}
          className={styles.results}
          onClick={() => seen.mutate(search.id)}
        >
          Vezi rezultatele <Icon name="chevron-right" size={18} />
        </Link>
      </header>

      {chips.length > 0 && (
        <ul className={styles.chips}>
          {chips.map((chip) => (
            <li key={chip} className={styles.chip}>
              {chip}
            </li>
          ))}
        </ul>
      )}

      <footer className={styles.footer}>
        <div className={styles.alerts}>
          <button
            type="button"
            role="switch"
            aria-checked={alertsOn}
            aria-label={`Alerte pe email pentru „${search.name}”`}
            className={styles.switch}
            disabled={frequency.isPending}
            onClick={toggleAlerts}
          >
            <span className={styles.track} />
            <span aria-hidden="true">{alertsOn ? "Alerte pornite" : "Alerte oprite"}</span>
          </button>

          {alertsOn && (
            <div className={styles.frequency}>
              <label htmlFor={selectId}>Frecvență</label>
              <FrequencySelect
                id={selectId}
                value={current}
                disabled={frequency.isPending}
                onChange={(value) => frequency.mutate(value)}
              />
            </div>
          )}
        </div>
        <div className={styles.actions}>
          <Button
            variant="secondary"
            size="sm"
            icon={<Icon name="edit" size={16} />}
            onClick={() => setEditing(true)}
          >
            Editează
          </Button>
          <Button
            variant="dangerOutline"
            size="sm"
            icon={<Icon name="trash" size={16} />}
            onClick={() => setConfirming(true)}
          >
            Șterge
          </Button>
        </div>
      </footer>

      {editing && <EditSavedSearchDialog search={search} onClose={() => setEditing(false)} />}

      <ConfirmDialog
        open={confirming}
        title="Ștergi căutarea?"
        message={`„${search.name}” se șterge și nu mai primești alerte pentru ea. Anunțurile nu se schimbă.`}
        confirmLabel="Șterge"
        tone="danger"
        loading={remove.isPending}
        onCancel={() => setConfirming(false)}
        onConfirm={() => remove.mutate(search.id, { onSettled: () => setConfirming(false) })}
      />
    </article>
  );
}
