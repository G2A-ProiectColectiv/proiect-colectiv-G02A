import type { Metadata } from "next";
import { Suspense } from "react";
import { AdminListingsView } from "@/features/admin/listings/views/AdminListingsView";

export const metadata: Metadata = { title: "Anunțuri" };

export default function AdminListingsPage() {
  // Vederea citeste filtrele din URL, deci are nevoie de Suspense.
  return (
    <Suspense fallback={null}>
      <AdminListingsView />
    </Suspense>
  );
}
