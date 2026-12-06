"use client";

import { useState } from "react";
import Link from "next/link";

import {
  getApiErrorMessage,
  getApiErrorStatus,
} from "@/shared/api/apiError";

import { Button } from "@/shared/components/Button";
import { EmptyState } from "@/shared/components/EmptyState";
import { Icon } from "@/shared/components/Icon";
import { Spinner } from "@/shared/components/Spinner";

import { VerificationStatusCard } from "@/features/verification/components/VerificationStatusCard";

import { DocumentViewer } from "../components/DocumentViewer";
import { CompareDataPanel } from "../components/CompareDataPanel";
import { DecisionForm } from "../components/DecisionForm";
import { RevokeDialog } from "../components/RevokeDialog";

import { useAdminVerification } from "../hooks/useAdminVerification";

import type {
  AdminVerificationDetails,
  AuditAction,
} from "../types";

import styles from "./AdminVerificationDetailsView.module.css";

interface AdminVerificationDetailsViewProps {
  verificationId: number;
}

// Etichetele actiunilor din istoricul verificarii.
const AUDIT_LABELS: Record<AuditAction, string> = {
  SUBMITTED: "Cerere depusă",
  DOCUMENT_VIEWED: "Document vizualizat",
  APPROVED: "Verificare aprobată",
  REJECTED: "Verificare respinsă",
  REVOKED: "Verificare retrasă",
  AUTO_REVOKED: "Verificare anulată automat",
  EXPIRED: "Verificare expirată",
  DOCUMENTS_DELETED: "Documente șterse",
};

// Formateaza data si ora unei actiuni.
function formatDateTime(value: string | null): string {
  if (!value) return "—";

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return "—";
  }

  return new Intl.DateTimeFormat("ro-RO", {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(date);
}

// Afiseaza detaliile unei cereri de verificare.
export function AdminVerificationDetailsView({
                                               verificationId,
                                             }: AdminVerificationDetailsViewProps) {
  const query = useAdminVerification(verificationId);

  const notFound =
    !Number.isInteger(verificationId) ||
    verificationId <= 0 ||
    getApiErrorStatus(query.error) === 404;

  const back = (
    <Link
      href="/admin/verifications"
      className={styles.back}
    >
      <Icon name="arrow-left" size={18} />
      Toate verificările
    </Link>
  );

  if (notFound) {
    return (
      <main className={styles.page}>
        {back}

        <EmptyState
          title="Verificarea nu există"
          description="Cererea nu mai este disponibilă sau linkul este greșit."
          icon={<Icon name="alert" size={26} />}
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
          title="Nu am putut încărca verificarea"
          description={getApiErrorMessage(query.error)}
          icon={<Icon name="alert" size={26} />}
          action={
            <Button onClick={() => query.refetch()}>
              Încearcă din nou
            </Button>
          }
        />
      </main>
    );
  }

  return (
    <main className={styles.page}>
      {back}

      <VerificationDetailsContent
        key={query.data.id}
        verification={query.data}
        onRefresh={() => {
          void query.refetch();
        }}
        isRefreshing={query.isFetching}
      />
    </main>
  );
}

interface VerificationDetailsContentProps {
  verification: AdminVerificationDetails;
  onRefresh: () => void;
  isRefreshing: boolean;
}

// Reuneste componentele necesare verificarii administrative.
function VerificationDetailsContent({
                                      verification,
                                      onRefresh,
                                      isRefreshing,
                                    }: VerificationDetailsContentProps) {
  const [revokeOpen, setRevokeOpen] = useState(false);

  const isPending = verification.status === "PENDING";

  const isApproved = verification.status === "APPROVED";

  const auditEntries = [...verification.auditEntries].sort(
    (first, second) =>
      new Date(second.createdAt).getTime() -
      new Date(first.createdAt).getTime(),
  );

  return (
    <>
      <header className={styles.header}>
        <div className={styles.heading}>
          <h1 className={styles.title}>
            Verificare #{verification.id}
          </h1>

          <p className={styles.description}>
            {verification.type === "IDENTITY"
              ? "Verificarea identității proprietarului"
              : "Verificarea proprietății"}
          </p>
        </div>

        <Button
          variant="secondary"
          loading={isRefreshing}
          onClick={onRefresh}
        >
          Actualizează
        </Button>
      </header>

      <VerificationStatusCard
        verification={{
          id: verification.id,
          type: verification.type,
          status: verification.status,
          listingId: verification.listingId,
          rejectionReason: verification.rejectionReason,
          adminComment: verification.adminComment,
          createdAt: verification.createdAt,
          decidedAt: verification.decidedAt,
          expiresAt: verification.expiresAt,
          nextStep: null,
        }}
        listingTitle={verification.listingTitle ?? undefined}
      />

      <div className={styles.layout}>
        <div className={styles.main}>
          <DocumentViewer
            verificationId={verification.id}
            documents={verification.documents}
          />
        </div>

        <aside className={styles.side}>
          <CompareDataPanel
            verification={verification}
          />

          {isPending && (
            <DecisionForm
              verification={verification}
            />
          )}

          {isApproved && (
            <section className={styles.revokeCard}>
              <h2 className={styles.sectionTitle}>
                Retragerea verificării
              </h2>

              <p className={styles.description}>
                Poți retrage această verificare dacă
                informațiile nu mai sunt corecte sau
                nu mai îndeplinesc condițiile necesare.
              </p>

              <Button
                variant="danger"
                fullWidth
                onClick={() => setRevokeOpen(true)}
              >
                Retrage verificarea
              </Button>

              <RevokeDialog
                verificationId={verification.id}
                open={revokeOpen}
                onClose={() => setRevokeOpen(false)}
              />
            </section>
          )}
        </aside>
      </div>

      <section className={styles.card}>
        <h2 className={styles.sectionTitle}>
          Informații suplimentare
        </h2>

        <dl className={styles.details}>
          <div className={styles.detail}>
            <dt>Data depunerii</dt>
            <dd>
              {formatDateTime(verification.createdAt)}
            </dd>
          </div>

          {verification.type === "IDENTITY" && (
            <div className={styles.detail}>
              <dt>Consimțământ acordat la</dt>
              <dd>
                {formatDateTime(
                  verification.consentGivenAt,
                )}
              </dd>
            </div>
          )}

          <div className={styles.detail}>
            <dt>Data deciziei</dt>
            <dd>
              {formatDateTime(verification.decidedAt)}
            </dd>
          </div>

          <div className={styles.detail}>
            <dt>Data expirării</dt>
            <dd>
              {formatDateTime(verification.expiresAt)}
            </dd>
          </div>

          <div className={styles.detail}>
            <dt>Administrator responsabil</dt>
            <dd>
              {verification.decidedBy !== null
                ? `#${verification.decidedBy}`
                : "—"}
            </dd>
          </div>
        </dl>
      </section>

      <section className={styles.card}>
        <div className={styles.sectionHeader}>
          <h2 className={styles.sectionTitle}>
            Istoricul verificării
          </h2>

          <Button
            variant="secondary"
            size="sm"
            loading={isRefreshing}
            onClick={onRefresh}
          >
            Actualizează istoricul
          </Button>
        </div>

        <p className={styles.description}>
          Acțiunile asociate acestei cereri, inclusiv
          accesarea documentelor și deciziile
          administratorilor.
        </p>

        {auditEntries.length === 0 ? (
          <p className={styles.empty}>
            Nu există acțiuni înregistrate.
          </p>
        ) : (
          <ol className={styles.timeline}>
            {auditEntries.map((entry) => (
              <li
                key={entry.id}
                className={styles.timelineItem}
              >
                <div
                  className={styles.timelineMarker}
                  aria-hidden="true"
                />

                <div className={styles.timelineContent}>
                  <strong className={styles.action}>
                    {AUDIT_LABELS[entry.action]}
                  </strong>

                  <span className={styles.date}>
                    {formatDateTime(entry.createdAt)}
                  </span>

                  <span className={styles.actor}>
                    {entry.actorId !== null
                      ? `Utilizator #${entry.actorId}`
                      : "Acțiune automată a sistemului"}
                  </span>
                </div>
              </li>
            ))}
          </ol>
        )}
      </section>
    </>
  );
}
