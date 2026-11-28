import type { Metadata } from "next";
import { Suspense } from "react";
import { AdminRequestDetailsView } from "@/features/admin/requests/views/AdminRequestDetailsView";
import { Spinner } from "@/shared/components/Spinner";

export const metadata: Metadata = { title: "Cerere - administrare" };

type RequestParams = PageProps<"/admin/requests/[id]">["params"];

/* Cu `cacheComponents` activ, parametrii din URL se citesc intr-un `Suspense`. */
async function AdminRequestRoute({ params }: { params: RequestParams }) {
  const { id } = await params;
  return <AdminRequestDetailsView requestId={Number(id)} />;
}

export default function AdminRequestPage({ params }: PageProps<"/admin/requests/[id]">) {
  return (
    <Suspense fallback={<Spinner size="lg" />}>
      <AdminRequestRoute params={params} />
    </Suspense>
  );
}
