import type { Metadata } from "next";
import { Suspense } from "react";

import { AdminReportsView } from
    "@/features/admin/reports/views/AdminReportsView";

export const metadata: Metadata = {
  title: "Rapoarte",
};

// Afiseaza pagina administrativa a rapoartelor.
export default function AdminReportsPage() {
  return (
    <Suspense fallback={null}>
      <AdminReportsView />
    </Suspense>
  );
}
