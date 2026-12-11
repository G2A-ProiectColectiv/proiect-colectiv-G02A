import { Suspense, type ReactNode } from "react";
import { AdminLayout } from "@/features/admin/layout/AdminLayout";

export default function AdminRootLayout({ children }: { children: ReactNode }) {
  // Paginile dinamice citesc date din ruta in browser, deci au nevoie de Suspense.
  return (
    <Suspense fallback={null}>
      <AdminLayout>{children}</AdminLayout>
    </Suspense>
  );
}
