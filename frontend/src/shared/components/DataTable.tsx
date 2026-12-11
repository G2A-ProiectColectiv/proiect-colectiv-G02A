import type { ReactNode } from "react";
import { Icon } from "./Icon";
import styles from "./DataTable.module.css";

export type SortDirection = "asc" | "desc";

export interface DataTableColumn<T> {
  /** Cheie unica a coloanei. */
  key: string;
  header: string;
  /** Continutul celulei pentru un rand. */
  render: (row: T) => ReactNode;
  /** Numele campului trimis in `sort` (ex. `lastName`). Fara el, coloana nu se sorteaza. */
  sortKey?: string;
  /** Directia la primul click pe antet (implicit `asc`). */
  firstDirection?: SortDirection;
  /** Pe telefon, randul devine card, iar antetul coloanei apare ca eticheta. `false` ascunde eticheta. */
  showLabelOnMobile?: boolean;
}

export interface DataTableProps<T> {
  /** Descrierea tabelului pentru cititoarele de ecran. */
  caption: string;
  columns: DataTableColumn<T>[];
  rows: T[];
  getRowKey: (row: T) => string | number;
  /** Sortarea curenta, in forma din API: `lastName,asc`. */
  sort?: string;
  onSortChange?: (sort: string) => void;
  /** Afisat cand nu exista randuri. */
  emptyState?: ReactNode;
  /** Datele se reincarca: tabelul ramane vizibil, dar mai sters. */
  busy?: boolean;
  /** Spatiu mai mic intre coloane, pentru tabelele cu multe coloane. */
  compact?: boolean;
}

function parseSort(sort: string | undefined): { field: string; direction: SortDirection } | null {
  if (!sort) return null;
  const [field, direction] = sort.split(",");
  if (!field) return null;
  return { field, direction: direction === "desc" ? "desc" : "asc" };
}

/**
 * Tabel generic: coloane descrise prin configurare, sortare pe antet si stare goala.
 * Pe ecrane inguste fiecare rand devine un card, deci nu are nevoie de derulare orizontala.
 */
export function DataTable<T>({
  caption,
  columns,
  rows,
  getRowKey,
  sort,
  onSortChange,
  emptyState,
  busy = false,
  compact = false,
}: DataTableProps<T>) {
  const current = parseSort(sort);

  if (rows.length === 0 && emptyState) return <>{emptyState}</>;

  function nextSort(column: DataTableColumn<T>): string {
    const first = column.firstDirection ?? "asc";
    if (!current || current.field !== column.sortKey) return `${column.sortKey},${first}`;
    return `${column.sortKey},${current.direction === "asc" ? "desc" : "asc"}`;
  }

  return (
    <div className={styles.wrapper} aria-busy={busy || undefined}>
      <table className={`${styles.table} ${compact ? styles.compact : ""}`}>
        <caption className={styles.caption}>{caption}</caption>
        <thead className={styles.head}>
          <tr>
            {columns.map((column) => {
              const isSorted = column.sortKey !== undefined && current?.field === column.sortKey;
              const ariaSort = isSorted
                ? current.direction === "asc"
                  ? "ascending"
                  : "descending"
                : column.sortKey
                  ? "none"
                  : undefined;

              return (
                <th key={column.key} scope="col" className={styles.th} aria-sort={ariaSort}>
                  {column.sortKey && onSortChange ? (
                    <button
                      type="button"
                      className={`${styles.sortButton} ${isSorted ? styles.sorted : ""}`}
                      onClick={() => onSortChange(nextSort(column))}
                    >
                      {column.header}
                      <span
                        className={`${styles.arrow} ${isSorted && current.direction === "desc" ? styles.down : ""}`}
                        aria-hidden="true"
                      >
                        <Icon name="arrow-left" size={14} />
                      </span>
                    </button>
                  ) : (
                    column.header
                  )}
                </th>
              );
            })}
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={getRowKey(row)} className={styles.row}>
              {columns.map((column) => (
                <td
                  key={column.key}
                  className={`${styles.cell} ${column.showLabelOnMobile === false ? styles.noLabel : ""}`}
                  data-label={column.header}
                >
                  {column.render(row)}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
