import Link from "next/link";
import { ListingStatusBadge } from "@/features/listings/components/ListingStatusBadge";
import { DataTable, type DataTableColumn } from "@/shared/components/DataTable";
import { formatDate, formatPrice } from "@/features/listings/utils/formatters";
import type { AdminListingSummary } from "../types";
import styles from "./ListingsTable.module.css";

export interface ListingsTableProps {
  listings: AdminListingSummary[];
  sort: string;
  onSortChange: (sort: string) => void;
  busy?: boolean;
}

export function ListingsTable({ listings, sort, onSortChange, busy }: ListingsTableProps) {
  const columns: DataTableColumn<AdminListingSummary>[] = [
    {
      key: "title",
      header: "Titlu",
      sortKey: "title",
      showLabelOnMobile: false,
      render: (listing) => (
        <Link href={`/admin/listings/${listing.id}`} className={styles.title}>
          {listing.title}
        </Link>
      ),
    },
    {
      key: "owner",
      header: "Proprietar",
      render: (listing) => (
        <div className={styles.owner}>
          <span className={styles.ownerName}>
            {listing.owner.firstName} {listing.owner.lastName}
          </span>
          <span className={styles.ownerEmail}>{listing.owner.email}</span>
        </div>
      ),
    },
    {
      key: "city",
      header: "Oraș",
      render: (listing) => listing.city,
    },
    {
      key: "price",
      header: "Preț",
      sortKey: "price",
      render: (listing) => (
        <span className={styles.price}>{formatPrice(listing.price, listing.currency)}</span>
      ),
    },
    {
      key: "status",
      header: "Status",
      render: (listing) => <ListingStatusBadge status={listing.status} />,
    },

    {
      key: "openReports",
      header: "Rapoarte",
      render: (listing) => {
        const count = listing.openReports;

        if (count == null) {
          return <span className={styles.noReports}>—</span>;
        }

        return count > 0 ? (
          <Link
            href={`/admin/reports/LISTING/${listing.id}`}
            className={styles.reportLink}
            aria-label={`Vezi cele ${count} rapoarte deschise pentru ${listing.title}`}
          >
            {count}
          </Link>
        ) : (
          <span className={styles.noReports}>0</span>
        );
      },
    },

    {
      key: "createdAt",
      header: "Adăugat",
      sortKey: "createdAt",
      firstDirection: "desc",
      render: (listing) => formatDate(listing.createdAt),
    },
    {
      key: "actions",
      header: "Acțiuni",
      showLabelOnMobile: false,
      render: (listing) => (
        <Link
          href={`/admin/listings/${listing.id}`}
          className={styles.open}
          aria-label={`Deschide anunțul ${listing.title}`}
        >
          Deschide
        </Link>
      ),
    },
  ];

  return (
    <DataTable
      caption="Anunțurile platformei"
      columns={columns}
      rows={listings}
      getRowKey={(listing) => listing.id}
      sort={sort}
      onSortChange={onSortChange}
      busy={busy}
    />
  );
}
