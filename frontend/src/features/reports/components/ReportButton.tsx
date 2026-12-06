"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";

import { useAuth } from "@/features/auth/context/AuthContext";
import { Button } from "@/shared/components/Button";
import { Icon } from "@/shared/components/Icon";

import { ReportDialog } from "./ReportDialog";
import type { ReportTargetType } from "../types";

import styles from "./ReportButton.module.css";

interface ReportButtonProps {
  targetType: ReportTargetType;
  targetId: number;
  ownerId: number;
}

// Afiseaza butonul de raportare pentru utilizatorii eligibili.
export function ReportButton({
                               targetType,
                               targetId,
                               ownerId,
                             }: ReportButtonProps) {
  const router = useRouter();
  const { user, isReady } = useAuth();

  const [open, setOpen] = useState(false);

  // Ascunde butonul pana la incarcarea sesiunii.
  if (!isReady) {
    return null;
  }

  // Administratorii nu pot trimite rapoarte.
  if (user?.role === "ADMIN") {
    return null;
  }

  // Utilizatorii nu isi pot raporta propriile elemente.
  if (user?.id === ownerId) {
    return null;
  }

  const label =
    targetType === "LISTING"
      ? "Raportează anunțul"
      : "Raportează cererea";

  // Redirectioneaza vizitatorul la login sau deschide dialogul.
  function handleReportClick() {
    if (!user) {
      const next =
        window.location.pathname +
        window.location.search;

      router.push(
        `/login?next=${encodeURIComponent(next)}`
      );

      return;
    }

    setOpen(true);
  }

  return (
    <div className={styles.container}>
      <Button
        type="button"
        variant="text"
        size="sm"
        className={styles.reportButton}
        icon={<Icon name="alert" size={18} />}
        onClick={handleReportClick}
      >
        {label}
      </Button>

      {user && (
        <ReportDialog
          open={open}
          targetType={targetType}
          targetId={targetId}
          onClose={() => setOpen(false)}
        />
      )}
    </div>
  );
}
