"use client";

import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { getApiErrorMessage } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { ConfirmDialog } from "@/shared/components/ConfirmDialog";
import { Icon } from "@/shared/components/Icon";
import { toast } from "@/shared/components/Toaster";
import { BLOCK_REASON_LABELS, BLOCK_REASONS } from "@/shared/types/moderation";
import { BlockContentDialog } from "@/features/admin/listings/components/BlockContentDialog";
import { DeleteContentDialog } from "@/features/admin/listings/components/DeleteContentDialog";
import { RequestStatusBadge } from "@/features/rentalRequests/components/RequestStatusBadge";
import { formatDate } from "@/features/listings/utils/formatters";
import { useBlockRequest } from "../hooks/useBlockRequest";
import { useDeleteAdminRequest } from "../hooks/useDeleteAdminRequest";
import { useUnblockRequest } from "../hooks/useUnblockRequest";
import type { AdminRequestDetails } from "../types";
import styles from "./RequestAdminPanel.module.css";

type OpenDialog = "block" | "unblock" | "delete" | null;

export interface RequestAdminPanelProps {
  request: AdminRequestDetails;
}

/** Datele interne ale cererii si actiunile adminului: blocare, deblocare, stergere. */
export function RequestAdminPanel({ request }: RequestAdminPanelProps) {
  const router = useRouter();
  const [dialog, setDialog] = useState<OpenDialog>(null);
  const block = useBlockRequest();
  const unblock = useUnblockRequest();
  const remove = useDeleteAdminRequest();

  const { status } = request;
  const canBlock = status === "ACTIVE" || status === "FOUND" || status === "CLOSED";
  const canUnblock = status === "BLOCKED";
  const canDelete = status !== "DELETED";
  const close = () => setDialog(null);

  return (
    <section className={styles.panel} aria-label="Administrare cerere">
      <div className={styles.head}>
        <h2 className={styles.heading}>Administrare</h2>
        <RequestStatusBadge status={status} />
      </div>

      <dl className={styles.facts}>
        <div>
          <dt>ID cerere</dt>
          <dd>{request.id}</dd>
        </div>
        <div>
          <dt>Chiriaș</dt>
          <dd>
            <Link
              href={`/admin/users?search=${encodeURIComponent(request.tenant.email)}`}
              className={styles.link}
            >
              {request.tenant.firstName} {request.tenant.lastName}
            </Link>
            <span className={styles.email}>{request.tenant.email}</span>
          </dd>
        </div>
        <div>
          <dt>Adăugată</dt>
          <dd>{formatDate(request.createdAt)}</dd>
        </div>
        <div>
          <dt>Ultima modificare</dt>
          <dd>{formatDate(request.updatedAt)}</dd>
        </div>
      </dl>

      {status === "BLOCKED" && (
        <div className={styles.blocked} role="note">
          <strong>Blocată{request.blockedAt ? ` la ${formatDate(request.blockedAt)}` : ""}</strong>
          {request.blockReason && <span>Motiv: {BLOCK_REASON_LABELS[request.blockReason]}</span>}
          {request.blockComment && <span>Comentariu: {request.blockComment}</span>}
        </div>
      )}

      <div className={styles.actions}>
        {canBlock && (
          <Button
            variant="dangerOutline"
            icon={<Icon name="alert" size={18} />}
            onClick={() => setDialog("block")}
          >
            Blochează
          </Button>
        )}
        {canUnblock && (
          <Button variant="secondary" onClick={() => setDialog("unblock")}>
            Deblochează
          </Button>
        )}
        {canDelete && (
          <Button
            variant="danger"
            icon={<Icon name="trash" size={18} />}
            onClick={() => setDialog("delete")}
          >
            Șterge
          </Button>
        )}
      </div>

      <BlockContentDialog
        open={dialog === "block"}
        title="Blochezi cererea?"
        message={`Cererea „${request.title}" dispare din căutarea proprietarilor. Chiriașul vede motivul.`}
        reasons={BLOCK_REASONS}
        loading={block.isPending}
        onCancel={close}
        onConfirm={(values) =>
          block.mutate(
            {
              id: request.id,
              request: { reason: values.reason, comment: values.comment || undefined },
            },
            {
              onSuccess: () => {
                toast.success("Cererea a fost blocată.");
                close();
              },
              onError: (error) =>
                toast.error(getApiErrorMessage(error, "Nu am putut bloca cererea.")),
            },
          )
        }
      />

      <ConfirmDialog
        open={dialog === "unblock"}
        title="Deblochezi cererea?"
        message="Cererea redevine vizibilă pentru proprietari și revine la statusul Activă."
        confirmLabel="Deblochează"
        loading={unblock.isPending}
        onCancel={close}
        onConfirm={() =>
          unblock.mutate(request.id, {
            onSuccess: () => {
              toast.success("Cererea a fost deblocată.");
              close();
            },
            onError: (error) => {
              toast.error(getApiErrorMessage(error, "Nu am putut debloca cererea."));
              close();
            },
          })
        }
      />

      <DeleteContentDialog
        open={dialog === "delete"}
        title="Ștergi cererea?"
        message={`Cererea „${request.title}" este ștearsă din platformă. Acțiunea nu poate fi anulată.`}
        reasons={BLOCK_REASONS}
        loading={remove.isPending}
        onCancel={close}
        onConfirm={(values) =>
          remove.mutate(
            { id: request.id, request: { reason: values.reason } },
            {
              onSuccess: () => {
                toast.success("Cererea a fost ștearsă.");
                router.push("/admin/requests");
              },
              onError: (error) =>
                toast.error(getApiErrorMessage(error, "Nu am putut șterge cererea.")),
            },
          )
        }
      />
    </section>
  );
}
