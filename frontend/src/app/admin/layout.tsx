import { Suspense, type ReactNode } from "react";
import { AdminLayout } from "@/features/admin/layout/AdminLayout";

export default function AdminRootLayout({ children }: { children: ReactNode }) {
  // Meniul citeste ruta curenta (`usePathname`), deci are nevoie de Suspense la paginile dinamice.
  return (
    <Suspense fallback={null}>
      <AdminLayout>{children}</AdminLayout>
    </Suspense>
  );
}
