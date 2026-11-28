import type { Metadata } from "next";
import { Suspense } from "react";
import { AdminUsersView } from "@/features/admin/users/views/AdminUsersView";

export const metadata: Metadata = { title: "Utilizatori" };

export default function AdminUsersPage() {
  // Vederea citeste filtrele din URL, deci are nevoie de Suspense.
  return (
    <Suspense fallback={null}>
      <AdminUsersView />
    </Suspense>
  );
}
