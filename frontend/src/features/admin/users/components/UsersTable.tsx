import { Fragment } from "react";
import { Avatar } from "@/shared/components/Avatar";
import { Button } from "@/shared/components/Button";
import { DataTable, type DataTableColumn } from "@/shared/components/DataTable";
import { Icon } from "@/shared/components/Icon";
import { formatDate } from "@/features/listings/utils/formatters";
import type { AdminUserRole, AdminUserSummary } from "../types";
import { UserActivityLinks } from "./UserActivityLinks";
import styles from "./UsersTable.module.css";

export const ROLE_LABELS: Record<AdminUserRole, string> = {
  TENANT: "Chiriaș",
  LANDLORD: "Proprietar",
};

export interface UsersTableProps {
  users: AdminUserSummary[];
  sort: string;
  onSortChange: (sort: string) => void;
  onEdit: (user: AdminUserSummary) => void;
  onDelete: (user: AdminUserSummary) => void;
  busy?: boolean;
}

export function UsersTable({ users, sort, onSortChange, onEdit, onDelete, busy }: UsersTableProps) {
  const columns: DataTableColumn<AdminUserSummary>[] = [
    {
      key: "user",
      header: "Utilizator",
      sortKey: "lastName",
      showLabelOnMobile: false,
      render: (user) => (
        <div className={styles.user}>
          <Avatar firstName={user.firstName} lastName={user.lastName} avatarUrl={user.avatarUrl} />
          <span className={styles.name}>
            {user.firstName} {user.lastName}
          </span>
        </div>
      ),
    },
    {
      key: "email",
      header: "Email",
      sortKey: "email",
      render: (user) => {
        // Daca nu incape pe un rand, adresa se rupe doar inainte de "@" sau de un punct din nume.
        const [local, domain] = user.email.split("@");
        return (
          <span className={styles.email}>
            {local.split(".").map((part, index) => (
              <Fragment key={index}>
                {index > 0 && (
                  <>
                    <wbr />.
                  </>
                )}
                {part}
              </Fragment>
            ))}
            <wbr />@{domain}
          </span>
        );
      },
    },
    {
      key: "phone",
      header: "Telefon",
      render: (user) =>
        user.phone ? (
          <span className={styles.nowrap}>{user.phone}</span>
        ) : (
          <span className={styles.muted}>-</span>
        ),
    },
    {
      key: "role",
      header: "Rol",
      render: (user) => (
        <span className={`${styles.role} ${user.role === "LANDLORD" ? styles.landlord : ""}`}>
          {ROLE_LABELS[user.role]}
        </span>
      ),
    },
    {
      key: "activity",
      header: "Activitate",
      render: (user) => <UserActivityLinks user={user} />,
    },
    {
      key: "createdAt",
      header: "Înregistrat",
      sortKey: "createdAt",
      firstDirection: "desc",
      render: (user) => <span className={styles.nowrap}>{formatDate(user.createdAt)}</span>,
    },
    {
      key: "actions",
      header: "Acțiuni",
      showLabelOnMobile: false,
      render: (user) => (
        <div className={styles.actions}>
          <Button
            variant="secondary"
            size="sm"
            icon={<Icon name="edit" size={16} />}
            aria-label={`Editează ${user.firstName} ${user.lastName}`}
            title="Editează"
            onClick={() => onEdit(user)}
          >
            <span className={styles.actionLabel}>Editează</span>
          </Button>
          <Button
            variant="dangerOutline"
            size="sm"
            icon={<Icon name="trash" size={16} />}
            aria-label={`Șterge ${user.firstName} ${user.lastName}`}
            title="Șterge"
            onClick={() => onDelete(user)}
          >
            <span className={styles.actionLabel}>Șterge</span>
          </Button>
        </div>
      ),
    },
  ];

  return (
    <DataTable
      caption="Utilizatorii platformei"
      columns={columns}
      rows={users}
      getRowKey={(user) => user.id}
      sort={sort}
      onSortChange={onSortChange}
      busy={busy}
      compact
    />
  );
}
