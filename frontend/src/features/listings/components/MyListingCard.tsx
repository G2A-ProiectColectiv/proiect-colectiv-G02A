import Image from "next/image";
import { Icon } from "@/shared/components/Icon";
import { imageUrl } from "@/shared/utils/imageUrl";
import { BLOCK_REASON_LABELS } from "@/shared/types/moderation";
import { PROPERTY_TYPE_LABELS } from "../constants/propertyTypes";
import type { ListingSummary } from "../types";
import {
  formatArea,
  formatBathrooms,
  formatDate,
  formatPrice,
  formatRooms,
} from "../utils/formatters";
import { ListingStatusActions } from "./ListingStatusActions";
import { ListingStatusBadge } from "./ListingStatusBadge";
import styles from "./MyListingCard.module.css";
import { LinkButton } from "@/shared/components/LinkButton";
import { VerifiedBadge } from "@/shared/components/VerifiedBadge";
import type { VerificationStatus } from "@/features/verification/types";

const VERIFICATION_STATUS_LABELS: Record<VerificationStatus, string> = {
  NOT_SUBMITTED: "Verificare nedepusă",
  PENDING: "Verificare în așteptare",
  APPROVED: "Verificare aprobată",
  REJECTED: "Verificare respinsă",
  REVOKED: "Verificare retrasă",
};

const VERIFICATION_NEXT_STEPS: Record<VerificationStatus, string> = {
  NOT_SUBMITTED: "Încarcă extrasul de carte funciară.",
  PENDING: "Așteaptă decizia administratorului.",
  APPROVED: "Nu sunt necesare alte acțiuni.",
  REJECTED: "Consultă motivul respingerii și retrimite documentele.",
  REVOKED: "Consultă motivul retragerii și solicită o nouă verificare.",
};

/** `imageUrl` poate întoarce `null` pentru o cale goală, iar `next/image` are nevoie de un text. */
function photoSrc(path: string): string {
  return imageUrl(path) ?? "";
}

export interface MyListingCardProps {
  listing: ListingSummary;
}

export function MyListingCard({ listing }: MyListingCardProps) {
  const details = [
    listing.type ? PROPERTY_TYPE_LABELS[listing.type] : null,
    listing.rooms !== undefined ? formatRooms(listing.rooms) : null,
    listing.bathrooms !== undefined ? formatBathrooms(listing.bathrooms) : null,
    listing.areaSqm !== undefined ? formatArea(listing.areaSqm) : null,
  ].filter((item): item is string => item !== null);

  const published = formatDate(listing.createdAt);
  const isBlocked = listing.status === "BLOCKED" || listing.blocked === true;

  const verification = listing.verification;
  const verificationStatus = verification?.status;

  const isVerified =
    verification?.identityVerified === true &&
    verification?.propertyVerified === true;

  const canRequestVerification =
    listing.status === "ACTIVE" &&
    !isBlocked &&
    !isVerified &&
    verificationStatus !== "PENDING";

  const nextStep =
    verification?.nextStep ||
    (
      verification?.identityVerified === false
        ? "Verifică mai întâi identitatea."
        : verificationStatus
          ? VERIFICATION_NEXT_STEPS[verificationStatus]
          : verification?.message
    );

  return (
    <article className={styles.card}>
      <div className={styles.photo}>
        {listing.primaryImage ? (
          <Image
            src={photoSrc(listing.primaryImage)}
            alt=""
            fill
            sizes="(max-width: 640px) 100vw, 200px"
            unoptimized
            className={styles.img}
          />
        ) : (
          <Icon name="home" size={40} className={styles.placeholder} />
        )}
      </div>

      <div className={styles.body}>
        <div className={styles.top}>
          <h3 className={styles.title}>{listing.title}</h3>
          <ListingStatusBadge status={listing.status} />
        </div>

        <p className={styles.price}>
          {formatPrice(listing.price, listing.currency)}
          <span className={styles.perMonth}> / lună</span>
        </p>

        {listing.city && (
          <p className={styles.location}>
            <Icon name="pin" size={16} />
            {listing.city}
          </p>
        )}

        {details.length > 0 && (
          <p className={styles.meta}>
            {details.map((item) => (
              <span key={item}>{item}</span>
            ))}
            {published && <span>Publicat pe {published}</span>}
          </p>
        )}

        {isBlocked && (
          <div className={styles.blocked} role="note">
            <strong>Blocat de administrator</strong>
            {listing.blockReason && <span>Motiv: {BLOCK_REASON_LABELS[listing.blockReason]}</span>}
            {listing.blockComment && <span>{listing.blockComment}</span>}
            <span>Îl poți edita, dar nu îi poți schimba statusul cât timp este blocat.</span>
          </div>
        )}

        <section
          className={styles.verificationSection}
          aria-label="Starea verificării anunțului"
        >
          <h4 className={styles.verificationTitle}>
            Verificarea anunțului
          </h4>

          <VerifiedBadge verified={isVerified} />

          <p className={styles.verificationStatus}>
            {verificationStatus
              ? VERIFICATION_STATUS_LABELS[verificationStatus]
              : isVerified
                ? "Verificare aprobată"
                : "Starea verificării nu este disponibilă"}
          </p>

          {verificationStatus === "REVOKED" && (
            <div className={styles.revocationNote} role="note">
              <strong>Verificarea a fost retrasă</strong>

              <span>
        Motiv:{" "}
                {verification?.revocationReason || "Motiv nespecificat"}
      </span>
            </div>
          )}

          {nextStep && (
            <p className={styles.verificationDescription}>
              <strong>Următorul pas: </strong>
              {nextStep}
            </p>
          )}

          {canRequestVerification && (
            <div className={styles.verificationActions}>
              <LinkButton
                href={`/profile/verification?listingId=${listing.id}`}
                className={styles.verificationLink}
              >
                {verificationStatus === "REVOKED" ||
                verificationStatus === "REJECTED"
                  ? "Reia verificarea"
                  : "Verifică anunțul"}
              </LinkButton>
            </div>
          )}
        </section>

        <ListingStatusActions listing={listing} />
      </div>
    </article>
  );
}
