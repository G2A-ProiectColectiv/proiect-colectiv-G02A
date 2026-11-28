"use client";

import { getApiErrorMessage } from "@/shared/api/apiError";
import { ConfirmDialog } from "@/shared/components/ConfirmDialog";
import { toast } from "@/shared/components/Toaster";
import { useDeleteUser } from "../hooks/useDeleteUser";
import type { AdminUserSummary } from "../types";

export interface DeleteUserDialogProps {
  /** Utilizatorul de sters; `null` = dialog inchis. */
  user: Pick<AdminUserSummary, "id" | "firstName" | "lastName" | "email"> | null;
  onClose: () => void;
}

/** Confirmarea stergerii (ADM-08): arata numele si emailul, ca adminul sa nu stearga contul gresit. */
export function DeleteUserDialog({ user, onClose }: DeleteUserDialogProps) {
  const { mutate, isPending } = useDeleteUser();

  function confirm() {
    if (!user) return;
    mutate(user.id, {
      onSuccess: () => {
        toast.success("Utilizatorul a fost șters.");
        onClose();
      },
      onError: (error) => {
        toast.error(getApiErrorMessage(error, "Nu am putut șterge utilizatorul."));
        onClose();
      },
    });
  }

  return (
    <ConfirmDialog
      open={user !== null}
      title="Ștergi utilizatorul?"
      message={
        user
          ? `Contul lui ${user.firstName} ${user.lastName} (${user.email}) va fi anonimizat, iar utilizatorul își pierde imediat accesul. Acțiunea nu poate fi anulată.`
          : ""
      }
      confirmLabel="Șterge utilizatorul"
      tone="danger"
      loading={isPending}
      onConfirm={confirm}
      onCancel={onClose}
    />
  );
}
