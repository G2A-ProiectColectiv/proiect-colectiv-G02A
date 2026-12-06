"use client";

import { useMutation } from "@tanstack/react-query";
import { createReport } from "../api/reportsApi";

// Gestioneaza trimiterea raportului catre backend.
export function useCreateReport() {
  return useMutation({
    mutationFn: createReport,
    retry: false,
  });
}
