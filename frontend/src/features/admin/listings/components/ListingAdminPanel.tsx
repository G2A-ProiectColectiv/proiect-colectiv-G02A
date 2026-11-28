"use client";

import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { getApiErrorMessage } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { ConfirmDialog } from "@/shared/components/ConfirmDialog";
import { Icon } from "@/shared/components/Icon";
import { toast } from "@/shared/components/Toaster";
import { ListingStatusBadge } from "@/features/listings/components/ListingStatusBadge";
import { formatDate } from "@/features/listings/utils/formatters";
import { BLOCK_REASON_LABELS, BLOCK_REASONS } from "@/shared/types/moderation";
import { useBlockListing } from "../hooks/useBlockListing";
import { useDeleteAdminListing } from "../hooks/useDeleteAdminListing";
import { useUnblockListing } from "../hooks/useUnblockListing";
import type { AdminListingDetails } from "../types";
import { BlockContentDialog } from "./BlockContentDialog";
import { DeleteContentDialog } from "./DeleteContentDialog";
import styles from "./ListingAdminPanel.module.css";

type OpenDialog = "block" | "unblock" | "delete" | null;

export interface ListingAdminPanelProps {
  listing: AdminListingDetails;
}

/** Datele interne ale anuntului si actiunile adminului: blocare, deblocare, stergere. */
export function ListingAdminPanel({ listing }: ListingAdminPanelProps) {
  const router = useRouter();
  const [dialog, setDialog] = useState<OpenDialog>(null);
  const block = useBlockListing();
  const unblock = useUnblockListing();
  const remove = useDeleteAdminListing();

  const { status } = listing;
  const canBlock = status === "ACTIVE" || status === "RENTED" || status === "UNAVAILABLE";
  const canUnblock = status === "BLOCKED";
  const canDelete = status !== "DELETED";
  const close = () => setDialog(null);

  return (
    <section className={styles.panel} aria-label="Administrare anunț">
      <div className={styles.head}>
        <h2 className={styles.heading}>Administrare</h2>
        <ListingStatusBadge status={status} />
      </div>

      <dl className={styles.facts}>
        <div>
          <dt>ID anunț</dt>
          <dd>{listing.id}</dd>
        </div>
        <div>
          <dt>Proprietar</dt>
          <dd>
            <Link
              href={`/admin/users?search=${encodeURIComponent(listing.owner.email)}`}
              className={styles.link}
            >
              {listing.owner.firstName} {listing.owner.lastName}
            </Link>
            <span className={styles.email}>{listing.owner.email}</span>
          </dd>
        </div>
        <div>
          <dt>Adăugat</dt>
          <dd>{formatDate(listing.createdAt)}</dd>
        </div>
        <div>
          <dt>Ultima modificare</dt>
          <dd>{formatDate(listing.updatedAt)}</dd>
        </div>
      </dl>

      {status === "BLOCKED" && (
        <div className={styles.blocked} role="note">
          <strong>Blocat{listing.blockedAt ? ` la ${formatDate(listing.blockedAt)}` : ""}</strong>
          {listing.blockReason && <span>Motiv: {BLOCK_REASON_LABELS[listing.blockReason]}</span>}
          {listing.blockComment && <span>Comentariu: {listing.blockComment}</span>}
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
        title="Blochezi anunțul?"
        message={`Anunțul „${listing.title}" dispare din căutare și nu mai poate fi deschis de vizitatori. Proprietarul vede motivul.`}
        reasons={BLOCK_REASONS}
        loading={block.isPending}
        onCancel={close}
        onConfirm={(values) =>
          block.mutate(
            {
              id: listing.id,
              request: { reason: values.reason, comment: values.comment || undefined },
            },
            {
              onSuccess: () => {
                toast.success("Anunțul a fost blocat.");
                close();
              },
              onError: (error) =>
                toast.error(getApiErrorMessage(error, "Nu am putut bloca anunțul.")),
            },
          )
        }
      />

      <ConfirmDialog
        open={dialog === "unblock"}
        title="Deblochezi anunțul?"
        message="Anunțul redevine vizibil în căutare, cu statusul de dinainte de blocare."
        confirmLabel="Deblochează"
        loading={unblock.isPending}
        onCancel={close}
        onConfirm={() =>
          unblock.mutate(listing.id, {
            onSuccess: () => {
              toast.success("Anunțul a fost deblocat.");
              close();
            },
            onError: (error) => {
              toast.error(getApiErrorMessage(error, "Nu am putut debloca anunțul."));
              close();
            },
          })
        }
      />

      <DeleteContentDialog
        open={dialog === "delete"}
        title="Ștergi anunțul?"
        message={`Anunțul „${listing.title}" este șters definitiv din platformă. Acțiunea nu poate fi anulată.`}
        reasons={BLOCK_REASONS}
        loading={remove.isPending}
        onCancel={close}
        onConfirm={(values) =>
          remove.mutate(
            { id: listing.id, request: { reason: values.reason } },
            {
              onSuccess: () => {
                toast.success("Anunțul a fost șters.");
                router.push("/admin/listings");
              },
              onError: (error) =>
                toast.error(getApiErrorMessage(error, "Nu am putut șterge anunțul.")),
            },
          )
        }
      />
    </section>
  );
}