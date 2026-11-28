"use client";

import Link from "next/link";
import { getApiErrorMessage, getApiErrorStatus } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { EmptyState } from "@/shared/components/EmptyState";
import { Icon } from "@/shared/components/Icon";
import { Spinner } from "@/shared/components/Spinner";
import { RequestDetails } from "@/features/rentalRequests/components/RequestDetails";
import type { RentalRequestDetails } from "@/features/rentalRequests/types";
import { RequestAdminPanel } from "../components/RequestAdminPanel";
import { useAdminRequest } from "../hooks/useAdminRequest";
import styles from "./AdminRequestDetailsView.module.css";

export interface AdminRequestDetailsViewProps {
  requestId: number;
}

export function AdminRequestDetailsView({ requestId }: AdminRequestDetailsViewProps) {
  const query = useAdminRequest(requestId);
  const notFound =
    !Number.isInteger(requestId) || requestId <= 0 || getApiErrorStatus(query.error) === 404;

  const back = (
    <Link href="/admin/requests" className={styles.back}>
      <Icon name="arrow-left" size={18} />
      Toate cererile
    </Link>
  );

  if (notFound) {
    return (
      <main className={styles.page}>
        {back}
        <EmptyState
          title="Cererea nu există"
          description="Poate a fost ștearsă sau linkul este greșit."
          icon={<Icon name="search" size={26} />}
        />
      </main>
    );
  }

  if (query.isPending) {
    return (
      <main className={styles.center}>
        <Spinner size="lg" />
      </main>
    );
  }

  if (query.isError) {
    return (
      <main className={styles.page}>
        {back}
        <EmptyState
          title="Nu am putut încărca cererea"
          description={getApiErrorMessage(query.error)}
          icon={<Icon name="alert" size={26} />}
          action={<Button onClick={() => query.refetch()}>Încearcă din nou</Button>}
        />
      </main>
    );
  }

  const request = query.data;
  // Aceeasi componenta ca pe pagina proprietarilor; difera doar statusul (are in plus BLOCKED).
  const publicView = request as unknown as RentalRequestDetails;

  return (
    <main className={styles.page}>
      {back}
      <div className={styles.layout}>
        <div className={styles.main}>
          <RequestDetails request={publicView} />
        </div>
        <aside className={styles.side}>
          <RequestAdminPanel request={request} />
        </aside>
      </div>
    </main>
  );
}
