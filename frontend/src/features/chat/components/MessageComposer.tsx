"use client";

import { useState, type FormEvent, type KeyboardEvent } from "react";
import { Button } from "@/shared/components/Button";
import { Icon } from "@/shared/components/Icon";
import { MESSAGE_MAX_LENGTH, messageSchema } from "../schemas/messageSchema";
import styles from "./MessageComposer.module.css";

export interface MessageComposerProps {
  sending: boolean;
  /** Serverul a răspuns `429` (CHAT-15). */
  rateLimited: boolean;
  onSend: (body: string, onSent: () => void) => void;
}

export function MessageComposer({ sending, rateLimited, onSend }: MessageComposerProps) {
  const [body, setBody] = useState("");
  const valid = messageSchema.safeParse({ body }).success;
  const tooLong = body.length > MESSAGE_MAX_LENGTH;

  function submit() {
    if (sending || !valid) return;
    // Textul rămâne în câmp dacă trimiterea eșuează.
    onSend(body, () => setBody((current) => (current === body ? "" : current)));
  }

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    submit();
  }

  function onKeyDown(event: KeyboardEvent<HTMLTextAreaElement>) {
    // Enter trimite, Shift+Enter face rând nou.
    if (event.key === "Enter" && !event.shiftKey && !event.nativeEvent.isComposing) {
      event.preventDefault();
      submit();
    }
  }

  return (
    <div className={styles.composer}>
      {rateLimited && (
        <p className={styles.limit} role="alert">
          <strong>Trimiți prea repede.</strong> Poți trimite cel mult 30 de mesaje pe minut. Încearcă
          din nou peste câteva secunde.
        </p>
      )}

      <form className={styles.form} onSubmit={onSubmit}>
        <div className={styles.field}>
          <textarea
            className={`${styles.input} ${tooLong || rateLimited ? styles.invalid : ""}`}
            rows={2}
            placeholder="Scrie un mesaj..."
            aria-label="Mesaj"
            aria-invalid={tooLong || undefined}
            value={body}
            onChange={(event) => setBody(event.target.value)}
            onKeyDown={onKeyDown}
          />
          <span className={`${styles.counter} ${tooLong ? styles.over : ""}`}>
            {body.length} / {MESSAGE_MAX_LENGTH}
          </span>
        </div>

        <Button
          type="submit"
          className={styles.send}
          loading={sending}
          disabled={!valid}
          icon={<Icon name="send" />}
          aria-label="Trimite"
        >
          <span className={styles.sendText}>Trimite</span>
        </Button>
      </form>
    </div>
  );
}
