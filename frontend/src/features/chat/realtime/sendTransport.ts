/*
 * Strategia de trimitere (CHAT-07): WebSocket cât timp conexiunea e activă, altfel REST.
 * Amândouă respectă același contract: promisiunea se rezolvă când mesajul a fost acceptat
 * și eșuează cu o eroare în formatul HTTP, ca restul aplicației să nu facă diferența.
 */
import { AxiosError, type AxiosResponse } from "axios";
import { getConnectionStatus, publish } from "@/shared/realtime/stompClient";
import type { ApiError } from "@/shared/types/api";
import { sendMessage } from "../api/chatApi";
import type { Message } from "../types";

export interface SendTransport {
  send(conversationId: number, body: string): Promise<void>;
}

const CONFIRM_TIMEOUT_MS = 10_000;

interface PendingSend {
  conversationId: number;
  body: string;
  resolve: () => void;
  reject: (error: Error) => void;
}

/** Trimiterile prin WebSocket care își așteaptă confirmarea, în ordinea trimiterii. */
let pending: PendingSend[] = [];

function toHttpError(apiError: ApiError): AxiosError {
  const response = { status: apiError.status, data: apiError } as AxiosResponse;
  return new AxiosError(apiError.message, undefined, undefined, undefined, response);
}

function unconfirmed(): AxiosError {
  return toHttpError({
    status: 0,
    message: "Nu am primit confirmarea. Verifică dacă mesajul a ajuns înainte să-l retrimiți.",
    path: "/app/chat.send",
    timestamp: new Date().toISOString(),
  });
}

/** Serverul trimite mesajul și expeditorului: aceea este confirmarea. */
export function confirmSent(message: Message): void {
  const match = pending.find(
    (item) => item.conversationId === message.conversationId && item.body === message.body,
  );
  match?.resolve();
}

/** Un cadru de pe `/user/queue/errors` refuză cea mai veche trimitere în așteptare. */
export function rejectSend(apiError: ApiError): void {
  pending[0]?.reject(toHttpError(apiError));
}

export function rejectAllSends(): void {
  [...pending].forEach((item) => item.reject(unconfirmed()));
}

const webSocketTransport: SendTransport = {
  send(conversationId, body) {
    return new Promise((resolve, reject) => {
      const done = () => {
        clearTimeout(timer);
        pending = pending.filter((other) => other !== item);
      };
      const item: PendingSend = {
        conversationId,
        body,
        resolve: () => {
          done();
          resolve();
        },
        reject: (error) => {
          done();
          reject(error);
        },
      };
      const timer = setTimeout(() => item.reject(unconfirmed()), CONFIRM_TIMEOUT_MS);
      pending.push(item);
      if (!publish("/app/chat.send", { conversationId, body })) item.reject(unconfirmed());
    });
  },
};

const restTransport: SendTransport = {
  async send(conversationId, body) {
    await sendMessage(conversationId, body);
  },
};

export function selectTransport(): SendTransport {
  return getConnectionStatus() === "connected" ? webSocketTransport : restTransport;
}
