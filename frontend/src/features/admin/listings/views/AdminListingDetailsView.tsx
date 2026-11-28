"use client";

import Link from "next/link";
import { getApiErrorMessage, getApiErrorStatus } from "@/shared/api/apiError";
import { Button } from "@/shared/components/Button";
import { EmptyState } from "@/shared/components/EmptyState";
import { Icon } from "@/shared/components/Icon";
import { Spinner } from "@/shared/components/Spinner";
import { ListingDetails } from "@/features/listings/components/ListingDetails";
import { ListingGallery } from "@/features/listings/components/ListingGallery";
import type { ListingDetails as PublicListingDetails } from "@/features/listings/types";
import { ListingAdminPanel } from "../components/ListingAdminPanel";
import { useAdminListing } from "../hooks/useAdminListing";
import styles from "./AdminListingDetailsView.module.css";

export interface AdminListingDetailsViewProps {
  listingId: number;
}

export function AdminListingDetailsView({ listingId }: AdminListingDetailsViewProps) {
  const query = useAdminListing(listingId);
  const notFound =
    !Number.isInteger(listingId) || listingId <= 0 || getApiErrorStatus(query.error) === 404;

  const back = (
    <Link href="/admin/listings" className={styles.back}>
      <Icon name="arrow-left" size={18} />
      Toate anunțurile
    </Link>
  );

  if (notFound) {
    return (
      <main className={styles.page}>
        {back}
        <EmptyState
          title="Anunțul nu există"
          description="Poate a fost șters sau linkul este greșit."
          icon={<Icon name="home" size={26} />}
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
          title="Nu am putut încărca anunțul"
          description={getApiErrorMessage(query.error)}
          icon={<Icon name="alert" size={26} />}
          action={<Button onClick={() => query.refetch()}>Încearcă din nou</Button>}
        />
      </main>
    );
  }

  const listing = query.data;
  // Aceleasi componente ca pe pagina publica; difera doar statusul (are in plus BLOCKED).
  const publicView = listing as unknown as PublicListingDetails;

  return (
    <main className={styles.page}>
      {back}
      <div className={styles.layout}>
        <div className={styles.main}>
          <ListingGallery images={listing.images} title={listing.title} />
          <ListingDetails listing={publicView} />
        </div>
        <aside className={styles.side}>
          <ListingAdminPanel listing={listing} />
        </aside>
      </div>
    </main>
  );
}
