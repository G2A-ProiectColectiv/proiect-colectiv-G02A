import type { Metadata } from "next";
import { Suspense } from "react";
import { notFound } from "next/navigation";

import { AdminReportDetailsView } from
    "@/features/admin/reports/views/AdminReportDetailsView";

import { Spinner } from "@/shared/components/Spinner";

export const metadata: Metadata = {
  title: "Rapoarte - administrare",
};

type ReportParams =
  PageProps<"/admin/reports/[type]/[id]">["params"];

// Citeste si valideaza parametrii din URL.
async function AdminReportRoute({
                                  params,
                                }: {
  params: ReportParams;
}) {
  const { type, id } = await params;

  const targetId = Number(id);

  if (type !== "LISTING" && type !== "REQUEST") {
    notFound();
  }

  if (!Number.isInteger(targetId) || targetId <= 0) {
    notFound();
  }

  return (
    <AdminReportDetailsView
      targetType={type}
      targetId={targetId}
    />
  );
}

// Afiseaza pagina de detalii a rapoartelor.
export default function AdminReportPage({
                                          params,
                                        }: PageProps<"/admin/reports/[type]/[id]">) {
  return (
    <Suspense fallback={<Spinner size="lg" />}>
      <AdminReportRoute params={params} />
    </Suspense>
  );
}
