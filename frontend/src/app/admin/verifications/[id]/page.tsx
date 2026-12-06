import type { Metadata } from "next";
import { Suspense } from "react";

import { AdminVerificationDetailsView } from "@/features/admin/verifications/views/AdminVerificationDetailsView";
import { Spinner } from "@/shared/components/Spinner";

export const metadata: Metadata = {
  title: "Verificare - administrare",
};

type VerificationParams =
  PageProps<"/admin/verifications/[id]">["params"];

// Extrage identificatorul verificarii din URL.
async function AdminVerificationRoute({
                                        params,
                                      }: {
  params: VerificationParams;
}) {
  const { id } = await params;

  return (
    <AdminVerificationDetailsView
      verificationId={Number(id)}
    />
  );
}

// Afiseaza pagina de detalii a verificarii.
export default function AdminVerificationPage({
                                                params,
                                              }: PageProps<"/admin/verifications/[id]">) {
  return (
    <Suspense fallback={<Spinner size="lg" />}>
      <AdminVerificationRoute params={params} />
    </Suspense>
  );
}
