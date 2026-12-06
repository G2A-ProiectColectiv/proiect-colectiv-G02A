"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import { useAuth } from "@/features/auth/context/AuthContext";
import { useMyListings } from "@/features/listings/hooks/useMyListings";

import { Button } from "@/shared/components/Button";
import { Spinner } from "@/shared/components/Spinner";
import { Pagination } from "@/shared/components/Pagination";
import { ConfirmDialog } from "@/shared/components/ConfirmDialog";
import { getApiErrorMessage } from "@/shared/api/apiError";

import { IdentityVerificationForm } from "../components/IdentityVerificationForm";
import { PropertyVerificationForm } from "../components/PropertyVerificationForm";
import { VerificationStatusCard } from "../components/VerificationStatusCard";

import { useMyVerification } from "../hooks/useMyVerification";
import { useDeleteDocuments } from "../hooks/useDeleteDocuments";

import type {
  VerificationStatus,
  VerificationStatusDto,
} from "../types";

import styles from "./VerificationView.module.css";

import { useSearchParams } from "next/navigation";

import { useMyListing } from "@/features/listings/hooks/useMyListing";

const PAGE_SIZE = 10;

// Verifica daca statusul permite depunerea documentelor.
function canSubmit(status: VerificationStatus): boolean {
  return (
    status === "NOT_SUBMITTED" ||
    status === "REJECTED" ||
    status === "REVOKED"
  );
}

// Creeaza statusul initial pentru un anunt fara verificare.
function createInitialPropertyStatus(
  listingId: number
): VerificationStatusDto {
  return {
    id: null,
    type: "PROPERTY",
    status: "NOT_SUBMITTED",
    listingId,
    rejectionReason: null,
    adminComment: null,
    createdAt: null,
    decidedAt: null,
    expiresAt: null,
    nextStep: null,
  };
}

// Verifica rolul utilizatorului inainte de incarcarea paginii.
export function VerificationView() {
  const { user, isReady } = useAuth();

  if (!isReady) {
    return (
      <main className={styles.page}>
        <div className={styles.center}>
          <Spinner size="lg" />
        </div>
      </main>
    );
  }

  if (!user || user.role !== "LANDLORD") {
    return (
      <main className={styles.page}>
        <div className={styles.message}>
          <h1>Acces restricționat</h1>

          <p>
            Această pagină este disponibilă doar
            proprietarilor.
          </p>

          <Link href="/profile" className={styles.link}>
            Înapoi la profil
          </Link>
        </div>
      </main>
    );
  }

  return <VerificationContent key={user.id} />;
}

// Afiseaza si gestioneaza verificarile proprietarului.
function VerificationContent() {
  const verificationQuery = useMyVerification();

  const [currentTime, setCurrentTime] = useState(() => Date.now());

  const searchParams = useSearchParams();

  const rawListingId = searchParams.get("listingId");

  const requestedListingId = Number(rawListingId);

  const hasRequestedListing =
    rawListingId !== null &&
    Number.isSafeInteger(requestedListingId) &&
    requestedListingId > 0;

  const requestedListingQuery = useMyListing(
    hasRequestedListing ? requestedListingId : 0,
  );

// Actualizeaza timpul pentru verificarea datei de expirare.
  useEffect(() => {
    const interval = setInterval(() => {
      setCurrentTime(Date.now());
    }, 60_000);

    return () => clearInterval(interval);
  }, []);

  const [page, setPage] = useState(0);

  const [selectedListingId, setSelectedListingId] =
    useState<number | null>(null);

  const [deleteTarget, setDeleteTarget] =
    useState<number | null>(null);

  const [deleteError, setDeleteError] =
    useState<string | null>(null);

  const [deleteSuccess, setDeleteSuccess] =
    useState(false);

  const listingsQuery = useMyListings({
    page,
    size: PAGE_SIZE,
  });

  const deleteMutation = useDeleteDocuments();

  // Deschide dialogul de confirmare a stergerii.
  function openDeleteDialog(verificationId: number) {
    setDeleteError(null);
    setDeleteSuccess(false);
    setDeleteTarget(verificationId);
  }

  // Inchide dialogul daca nu exista o operatie in curs.
  function closeDeleteDialog() {
    if (!deleteMutation.isPending) {
      setDeleteTarget(null);
    }
  }

  // Solicita backendului stergerea documentelor.
  function handleDeleteDocuments() {
    if (deleteTarget === null) return;

    deleteMutation.mutate(deleteTarget, {
      onSuccess: () => {
        setDeleteTarget(null);
        setDeleteError(null);
        setDeleteSuccess(true);
        deleteMutation.reset();
      },

      onError: (error) => {
        setDeleteError(
          getApiErrorMessage(
            error,
            "Documentele nu au putut fi șterse."
          )
        );

        setDeleteTarget(null);
        deleteMutation.reset();
      },
    });
  }

  if (verificationQuery.isPending) {
    return (
      <main className={styles.page}>
        <div className={styles.center}>
          <Spinner size="lg" />
        </div>
      </main>
    );
  }

  if (verificationQuery.isError || !verificationQuery.data) {
    return (
      <main className={styles.page}>
        <div className={styles.message}>
          <h1>Verificările mele</h1>

          <p role="alert">
            {getApiErrorMessage(
              verificationQuery.error,
              "Nu am putut încărca verificările."
            )}
          </p>

          <Button
            onClick={() => void verificationQuery.refetch()}
          >
            Încearcă din nou
          </Button>
        </div>
      </main>
    );
  }

  const verification = verificationQuery.data;
  const identity = verification.identity;

  const identityApproved =
    identity.status === "APPROVED" &&
    (
      !identity.expiresAt ||
      new Date(identity.expiresAt).getTime() > currentTime
    );

  const pageListings = listingsQuery.data?.items ?? [];

  const requestedListing = requestedListingQuery.data;

  const listings =
    rawListingId === null
      ? pageListings
      : hasRequestedListing &&
      requestedListingQuery.isSuccess &&
      requestedListing
        ? [requestedListing]
        : [];

  return (
    <main className={styles.page}>
      <header className={styles.header}>
        <Link href="/profile" className={styles.link}>
          ← Înapoi la profil
        </Link>

        <h1 className={styles.title}>
          Verificările mele
        </h1>

        <p className={styles.description}>
          Verifică-ți identitatea și proprietățile
          pentru a crește încrederea chiriașilor.
        </p>

        <Link
          href="/how-we-verify"
          className={styles.link}
        >
          Află cum verificăm anunțurile
        </Link>
      </header>

      {deleteError && (
        <p className={styles.error} role="alert">
          {deleteError}
        </p>
      )}

      {deleteSuccess && (
        <p className={styles.success} role="status">
          Solicitarea de ștergere a documentelor
          a fost procesată cu succes.
        </p>
      )}

      <section
        className={styles.section}
        aria-labelledby="identity-heading"
      >
        <h2
          id="identity-heading"
          className={styles.sectionTitle}
        >
          Identitatea mea
        </h2>

        <VerificationStatusCard
          verification={identity}
        />

        {canSubmit(identity.status) && (
          <div className={styles.formCard}>
            <IdentityVerificationForm />
          </div>
        )}

        {identity.id !== null && (
          <div className={styles.actions}>
            <Button
              variant="secondary"
              disabled={deleteMutation.isPending}
              onClick={() => {
                if (identity.id !== null) {
                  openDeleteDialog(identity.id);
                }
              }}
            >
              Solicită ștergerea documentelor
            </Button>
          </div>
        )}
      </section>

      <section
        className={styles.section}
        aria-labelledby="properties-heading"
      >
        <h2
          id="properties-heading"
          className={styles.sectionTitle}
        >
          Verificarea proprietăților
        </h2>

        {!identityApproved && (
          <div className={styles.notice}>
            <strong>
              Verificarea proprietății nu este disponibilă
              momentan.
            </strong>

            <p>
              Identitatea ta trebuie să fie verificată
              înainte de a putea depune documentele
              pentru o proprietate.
            </p>
          </div>
        )}

        {rawListingId !== null && (
          <Link
            href="/profile/verification"
            className={styles.link}
          >
            Vezi toate proprietățile
          </Link>
        )}

        {rawListingId !== null && !hasRequestedListing && (
          <p role="alert">
            Identificatorul anunțului este invalid.
          </p>
        )}

        {hasRequestedListing &&
          requestedListingQuery.isPending && (
            <div className={styles.center}>
              <Spinner size="lg" />
            </div>
          )}

        {hasRequestedListing &&
          requestedListingQuery.isError && (
            <p role="alert">
              {getApiErrorMessage(
                requestedListingQuery.error,
                "Anunțul selectat nu a putut fi încărcat.",
              )}
            </p>
          )}

        {rawListingId === null && listingsQuery.isPending && (
          <div className={styles.center}>
            <Spinner size="lg" />
          </div>
        )}

        {listingsQuery.isError && (
          <div className={styles.message}>
            <p role="alert">
              Nu am putut încărca anunțurile tale.
            </p>

            <Button
              variant="secondary"
              onClick={() => void listingsQuery.refetch()}
            >
              Încearcă din nou
            </Button>
          </div>
        )}

        {rawListingId === null &&
          listingsQuery.isSuccess &&
          listings.length === 0 && (
            <div className={styles.message}>
              <p>
                Nu există anunțuri pe această pagină.
              </p>

              <Link
                href="/my-listings"
                className={styles.link}
              >
                Mergi la anunțurile mele
              </Link>
            </div>
          )}

        {listings.map((listing) => {
          const propertyVerification =
            verification.properties.find(
              (item) => item.listingId === listing.id
            ) ?? createInitialPropertyStatus(listing.id);

          const isSelected =
            hasRequestedListing ||
            selectedListingId === listing.id;

          const canVerifyProperty =
            identityApproved &&
            listing.status === "ACTIVE" &&
            canSubmit(propertyVerification.status);

          return (
            <article
              key={listing.id}
              className={styles.property}
            >
              <VerificationStatusCard
                verification={propertyVerification}
                listingTitle={listing.title}
              />

              <div className={styles.actions}>
                {canVerifyProperty && !hasRequestedListing && (
                  <Button
                    variant="secondary"
                    onClick={() =>
                      setSelectedListingId(
                        isSelected ? null : listing.id
                      )
                    }
                  >
                    {isSelected
                      ? "Închide formularul"
                      : "Verifică anunțul"}
                  </Button>
                )}

                {propertyVerification.id !== null && (
                  <Button
                    variant="secondary"
                    disabled={deleteMutation.isPending}
                    onClick={() => {
                      if (propertyVerification.id !== null) {
                        openDeleteDialog(
                          propertyVerification.id
                        );
                      }
                    }}
                  >
                    Solicită ștergerea documentelor
                  </Button>
                )}
              </div>

              {canVerifyProperty && isSelected && (
                <div className={styles.formCard}>
                  <PropertyVerificationForm
                    key={listing.id}
                    listingId={listing.id}
                  />
                </div>
              )}
            </article>
          );
        })}

        { rawListingId === null && listingsQuery.data && (
          <Pagination
            page={listingsQuery.data.page}
            totalPages={listingsQuery.data.totalPages}
            onPageChange={(nextPage) => {
              setSelectedListingId(null);
              setPage(nextPage);
            }}
            ariaLabel="Paginarea proprietăților"
          />
        )}
      </section>

      <ConfirmDialog
        open={deleteTarget !== null}
        title="Ștergerea documentelor"
        message="Sigur dorești să soliciți ștergerea documentelor asociate acestei verificări?"
        confirmLabel="Solicită ștergerea"
        tone="danger"
        loading={deleteMutation.isPending}
        onConfirm={handleDeleteDocuments}
        onCancel={closeDeleteDialog}
      />
    </main>
  );
}
