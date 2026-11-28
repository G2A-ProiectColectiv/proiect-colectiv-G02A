import type { Metadata } from "next";
import { Suspense } from "react";
import { AdminListingDetailsView } from "@/features/admin/listings/views/AdminListingDetailsView";
import { Spinner } from "@/shared/components/Spinner";

export const metadata: Metadata = { title: "Anunț - administrare" };

type ListingParams = PageProps<"/admin/listings/[id]">["params"];

/* Cu `cacheComponents` activ, parametrii din URL se citesc intr-un `Suspense`. */
async function AdminListingRoute({ params }: { params: ListingParams }) {
  const { id } = await params;
  return <AdminListingDetailsView listingId={Number(id)} />;
}

export default function AdminListingPage({ params }: PageProps<"/admin/listings/[id]">) {
  return (
    <Suspense fallback={<Spinner size="lg" />}>
      <AdminListingRoute params={params} />
    </Suspense>
  );
}
