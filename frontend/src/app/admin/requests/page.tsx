import type { Metadata } from "next";
import { Suspense } from "react";
import { AdminRequestsView } from "@/features/admin/requests/views/AdminRequestsView";

export const metadata: Metadata = { title: "Cereri" };

export default function AdminRequestsPage() {
  // Vederea citeste filtrele din URL, deci are nevoie de Suspense.
  return (
    <Suspense fallback={null}>
      <AdminRequestsView />
    </Suspense>
  );
}