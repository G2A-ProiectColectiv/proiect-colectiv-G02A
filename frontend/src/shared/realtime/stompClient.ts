/*
 * Singurul client STOMP al aplicației (etapa 2.8). Browserul se conectează direct la backend,
 * la `NEXT_PUBLIC_WS_URL`. Fără această variabilă nu se conectează și rămâne varianta REST.
 */
import { Client, ReconnectionTimeMode, type IFrame } from "@stomp/stompjs";
import { decodeToken, isTokenExpired } from "@/shared/auth/decodeToken";
import { getToken } from "@/shared/auth/tokenCookie";

export type ConnectionStatus = "connected" | "disconnected" | "interrupted";

export interface Subscription {
  destination: string;
  onMessage: (payload: unknown) => void;
}

const WS_URL = process.env.NEXT_PUBLIC_WS_URL;

let client: Client | null = null;
let status: ConnectionStatus = "disconnected";
const listeners = new Set<() => void>();

function setStatus(next: ConnectionStatus) {
  if (status === next) return;
  status = next;
  listeners.forEach((listener) => listener());
}

export function getConnectionStatus(): ConnectionStatus {
  return status;
}

export function subscribeConnectionStatus(listener: () => void): () => void {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

function parseBody(frame: IFrame): unknown {
  try {
    return JSON.parse(frame.body);
  } catch {
    return null;
  }
}

/** Pornește conexiunea; abonările se refac la fiecare reconectare. */
export function connectStomp(subscriptions: Subscription[], onConnected: () => void): void {
  if (!WS_URL || typeof window === "undefined") return;
  disconnectStomp();

  const next = new Client({
    brokerURL: WS_URL,
    // Pauze tot mai lungi între încercări: 1 s, 2 s, 4 s ... cel mult 30 s.
    reconnectDelay: 1000,
    maxReconnectDelay: 30_000,
    reconnectTimeMode: ReconnectionTimeMode.EXPONENTIAL,
  });

  // Token-ul se citește din cookie la fiecare (re)conectare (NF-19).
  next.beforeConnect = async () => {
    const token = getToken();
    const decoded = token ? decodeToken(token) : null;
    if (!token || !decoded || isTokenExpired(decoded)) {
      await next.deactivate();
      return;
    }
    next.connectHeaders = { Authorization: `Bearer ${token}` };
  };

  next.onConnect = () => {
    for (const { destination, onMessage } of subscriptions) {
      next.subscribe(destination, (frame) => {
        const payload = parseBody(frame);
        if (payload !== null) onMessage(payload);
      });
    }
    setStatus("connected");
    onConnected();
  };

  next.onWebSocketClose = () => {
    if (client === next && status === "connected") setStatus("interrupted");
  };

  client = next;
  next.activate();
}

export function disconnectStomp(): void {
  const current = client;
  client = null;
  setStatus("disconnected");
  void current?.deactivate();
}

/** `false` dacă nu există conexiune; apelantul decide ce face (de obicei REST). */
export function publish(destination: string, body: object): boolean {
  if (!client?.connected) return false;
  client.publish({ destination, body: JSON.stringify(body) });
  return true;
}
