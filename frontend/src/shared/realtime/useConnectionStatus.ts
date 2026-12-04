"use client";

import { useSyncExternalStore } from "react";
import {
  getConnectionStatus,
  subscribeConnectionStatus,
  type ConnectionStatus,
} from "./stompClient";

export function useConnectionStatus(): ConnectionStatus {
  return useSyncExternalStore(
    subscribeConnectionStatus,
    getConnectionStatus,
    (): ConnectionStatus => "disconnected",
  );
}
