import type { Metadata } from "next";

import { AdminVerificationsView } from "@/features/admin/verifications/views/AdminVerificationsView";

export const metadata: Metadata = {
  title: "Verificări",
};

// Afiseaza lista administrativa a verificarilor.
export default function AdminVerificationsPage() {
  return <AdminVerificationsView />;
}
