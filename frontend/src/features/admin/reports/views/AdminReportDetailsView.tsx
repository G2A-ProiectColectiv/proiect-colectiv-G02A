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

import type { ReportTargetType } from "@/features/reports/types";

import { useAdminReportGroup } from "../hooks/useAdminReportGroup";

import { ReportedItemPreview } from "../components/ReportedItemPreview";
import { ReportItemList } from "../components/ReportItemList";
import { CloseReportDialog } from "../components/CloseReportDialog";

import styles from "./AdminReportDetailsView.module.css";

import { useQueryClient } from "@tanstack/react-query";

import { toast } from "@/shared/components/Toaster";

import { BLOCK_REASONS } from "@/shared/types/moderation";

import { BlockContentDialog } from
    "@/features/admin/listings/components/BlockContentDialog";

import { DeleteContentDialog } from
    "@/features/admin/listings/components/DeleteContentDialog";

import { useBlockListing } from
    "@/features/admin/listings/hooks/useBlockListing";

import { useDeleteAdminListing } from
    "@/features/admin/listings/hooks/useDeleteAdminListing";

import { useBlockRequest } from
    "@/features/admin/requests/hooks/useBlockRequest";

import { useDeleteAdminRequest } from
    "@/features/admin/requests/hooks/useDeleteAdminRequest";

import type {
  BlockContentFormValues,
  DeleteContentFormValues,
} from "@/features/admin/listings/schemas/moderationSchemas";

interface AdminReportDetailsViewProps {
  targetType: ReportTargetType;
  targetId: number;
}

// Afiseaza detaliile si actiunile pentru un grup de rapoarte.
export function AdminReportDetailsView({
                                         targetType,
                                         targetId,
                                       }: AdminReportDetailsViewProps) {
  const [closeDialogOpen, setCloseDialogOpen] =
    useState(false);

  const [moderationDialog, setModerationDialog] =
    useState<"block" | "delete" | null>(null);

  const queryClient = useQueryClient();

  const blockListing = useBlockListing();
  const deleteListing = useDeleteAdminListing();

  const blockRequest = useBlockRequest();
  const deleteRequest = useDeleteAdminRequest();

  const isListing = targetType === "LISTING";

  const block = isListing ? blockListing : blockRequest;
  const remove = isListing ? deleteListing : deleteRequest;

  const isModerating =
    block.isPending || remove.isPending;

  const query = useAdminReportGroup(
    targetType,
    targetId
  );

  const notFound =
    !Number.isInteger(targetId) ||
    targetId <= 0 ||
    getApiErrorStatus(query.error) === 404;

  const back = (
    <Link
      href="/admin/reports"
      className={styles.back}
    >
      <Icon name="arrow-left" size={18} />
      Toate rapoartele
    </Link>
  );

  if (notFound) {
    return (
      <main className={styles.page}>
        {back}

        <EmptyState
          title="Grupul de rapoarte nu există"
          description="Elementul nu a fost găsit sau linkul este greșit."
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
          title="Nu am putut încărca rapoartele"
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

  const group = query.data;

  const itemStatus = group.target.status;

  const canBlock = isListing
    ? ["ACTIVE", "RENTED", "UNAVAILABLE"].includes(itemStatus)
    : ["ACTIVE", "FOUND", "CLOSED"].includes(itemStatus);

  const canDelete =
    itemStatus !== "DELETED";

// Actualizeaza rapoartele dupa moderarea elementului.
  async function refreshReports() {
    setModerationDialog(null);

    await queryClient.invalidateQueries({
      queryKey: ["adminReports"],
    });
  }

// Blocheaza elementul raportat folosind API-ul existent.
  async function handleBlock(values: BlockContentFormValues) {
    if (isModerating || !canBlock) return;

    try {
      await block.mutateAsync({
        id: targetId,
        request: {
          reason: values.reason,
          comment: values.comment || undefined,
        },
      });

      toast.success(
        isListing
          ? "Anunțul a fost blocat."
          : "Cererea a fost blocată."
      );

      await refreshReports();
    } catch (error) {
      toast.error(
        getApiErrorMessage(
          error,
          "Elementul nu a putut fi blocat."
        )
      );
    }
  }

// Sterge elementul raportat folosind API-ul existent.
  async function handleDelete(values: DeleteContentFormValues) {
    if (isModerating || !canDelete) return;

    try {
      await remove.mutateAsync({
        id: targetId,
        request: {
          reason: values.reason,
        },
      });

      toast.success(
        isListing
          ? "Anunțul a fost șters."
          : "Cererea a fost ștearsă."
      );

      await refreshReports();
    } catch (error) {
      toast.error(
        getApiErrorMessage(
          error,
          "Elementul nu a putut fi șters."
        )
      );
    }
  }

  const openCount = group.reports.filter(
    (report) => report.status === "NEW"
  ).length;

  return (
    <main className={styles.page}>
      {back}

      <div className={styles.header}>
        <h1 className={styles.title}>
          Detalii rapoarte
        </h1>

        <p className={styles.description}>
          Analizează rapoartele și decide dacă sunt
          necesare măsuri administrative.
        </p>
      </div>

      <div className={styles.layout}>
        <div className={styles.main}>
          <ReportItemList reports={group.reports} />
        </div>

        <aside className={styles.side}>
          <ReportedItemPreview group={group} />

          <section className={styles.panel}>
            <h2 className={styles.heading}>
              Administrare rapoarte
            </h2>

            <div className={styles.summary}>
              <span>Rapoarte deschise</span>

              <strong className={styles.count}>
                {openCount}
              </strong>
            </div>

            {openCount > 0 ? (
              <Button
                disabled={query.isFetching}
                onClick={() => setCloseDialogOpen(true)}
              >
                Închide rapoartele
              </Button>
            ) : (
              <p className={styles.notice}>
                Nu există rapoarte deschise pentru
                acest element.
              </p>
            )}
          </section>

          {(canBlock || canDelete) && (
            <section className={styles.panel}>
              <h2 className={styles.heading}>
                Moderare element
              </h2>

              <p className={styles.notice}>
                Poți bloca sau șterge elementul dacă acesta
                încalcă regulile platformei.
              </p>

              <div className={styles.moderationActions}>
                {canBlock && (
                  <Button
                    variant="dangerOutline"
                    icon={<Icon name="alert" size={18} />}
                    disabled={isModerating || query.isFetching}
                    onClick={() => setModerationDialog("block")}
                  >
                    Blochează
                  </Button>
                )}

                {canDelete && (
                  <Button
                    variant="danger"
                    icon={<Icon name="trash" size={18} />}
                    disabled={isModerating || query.isFetching}
                    onClick={() => setModerationDialog("delete")}
                  >
                    Șterge
                  </Button>
                )}
              </div>
            </section>
          )}
        </aside>
      </div>

      <CloseReportDialog
        open={closeDialogOpen}
        targetType={targetType}
        targetId={targetId}
        onClose={() => setCloseDialogOpen(false)}
      />

      <BlockContentDialog
        open={moderationDialog === "block"}
        title={
          isListing
            ? "Blochezi anunțul?"
            : "Blochezi cererea?"
        }
        message={`Elementul „${group.target.title}” va fi blocat și nu va mai fi vizibil în căutare.`}
        reasons={BLOCK_REASONS}
        loading={block.isPending}
        onCancel={() => setModerationDialog(null)}
        onConfirm={handleBlock}
      />

      <DeleteContentDialog
        open={moderationDialog === "delete"}
        title={
          isListing
            ? "Ștergi anunțul?"
            : "Ștergi cererea?"
        }
        message={`Elementul „${group.target.title}” va fi șters. Acțiunea nu poate fi anulată.`}
        reasons={BLOCK_REASONS}
        loading={remove.isPending}
        onCancel={() => setModerationDialog(null)}
        onConfirm={handleDelete}
      />

    </main>
  );
}
