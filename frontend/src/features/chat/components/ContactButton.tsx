"use client";

import { useAuth } from "@/features/auth/context/AuthContext";
import { Button } from "@/shared/components/Button";
import { Icon } from "@/shared/components/Icon";
import { useStartConversation } from "../hooks/useStartConversation";
import type { StartConversationRequest } from "../types";
import styles from "./ContactButton.module.css";

export interface ContactButtonProps {
  target: StartConversationRequest;
  /** Proprietarul anunțului sau chiriașul cererii. */
  recipientId: number;
}

/**
 * Chiriașul contactează proprietarul unui anunț (CHAT-01), proprietarul contactează
 * chiriașul unei cereri (CHAT-02). Pentru oricine altcineva butonul nu apare.
 */
export function ContactButton({ target, recipientId }: ContactButtonProps) {
  const { user } = useAuth();
  const start = useStartConversation();
  const forListing = "listingId" in target;

  if (!user || user.id === recipientId || user.role !== (forListing ? "TENANT" : "LANDLORD")) {
    return null;
  }

  return (
    <Button
      fullWidth
      className={styles.button}
      loading={start.isPending}
      icon={<Icon name="message" />}
      onClick={() => start.mutate(target)}
    >
      {forListing ? "Contactează proprietarul" : "Contactează chiriașul"}
    </Button>
  );
}
