import Link from "next/link";
import { DataTable, type DataTableColumn } from "@/shared/components/DataTable";
import { RequestStatusBadge } from "@/features/rentalRequests/components/RequestStatusBadge";
import { formatBudget } from "@/features/rentalRequests/utils/formatters";
import { formatDate } from "@/features/listings/utils/formatters";
import type { AdminRequestSummary } from "../types";
import styles from "./RequestsTable.module.css";

export interface RequestsTableProps {
  requests: AdminRequestSummary[];
  sort: string;
  onSortChange: (sort: string) => void;
  busy?: boolean;
}

export function RequestsTable({ requests, sort, onSortChange, busy }: RequestsTableProps) {
  const columns: DataTableColumn<AdminRequestSummary>[] = [
    {
      key: "title",
      header: "Titlu",
      sortKey: "title",
      showLabelOnMobile: false,
      render: (request) => (
        <Link href={`/admin/requests/${request.id}`} className={styles.title}>
          {request.title}
        </Link>
      ),
    },
    {
      key: "tenant",
      header: "Chiriaș",
      render: (request) => (
        <div className={styles.tenant}>
          <span className={styles.tenantName}>
            {request.tenant.firstName} {request.tenant.lastName}
          </span>
          <span className={styles.tenantEmail}>{request.tenant.email}</span>
        </div>
      ),
    },
    {
      key: "city",
      header: "Oraș",
      render: (request) => request.city,
    },
    {
      key: "budget",
      header: "Buget",
      sortKey: "budgetMax",
      render: (request) => (
        <span className={styles.budget}>
          {formatBudget(request.budgetMin, request.budgetMax, request.currency)}
        </span>
      ),
    },
    {
      key: "status",
      header: "Status",
      render: (request) => <RequestStatusBadge status={request.status} />,
    },

    {
      key: "openReports",
      header: "Rapoarte",
      render: (request) => {
        const count = request.openReports;

        if (count == null) {
          return <span className={styles.noReports}>—</span>;
        }

        return count > 0 ? (
          <Link
            href={`/admin/reports/REQUEST/${request.id}`}
            className={styles.reportLink}
            aria-label={`Vezi cele ${count} rapoarte deschise pentru ${request.title}`}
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
      header: "Adăugată",
      sortKey: "createdAt",
      firstDirection: "desc",
      render: (request) => formatDate(request.createdAt),
    },
    {
      key: "actions",
      header: "Acțiuni",
      showLabelOnMobile: false,
      render: (request) => (
        <Link
          href={`/admin/requests/${request.id}`}
          className={styles.open}
          aria-label={`Deschide cererea ${request.title}`}
        >
          Deschide
        </Link>
      ),
    },
  ];

  return (
    <DataTable
      caption="Cererile platformei"
      columns={columns}
      rows={requests}
      getRowKey={(request) => request.id}
      sort={sort}
      onSortChange={onSortChange}
      busy={busy}
    />
  );
}
