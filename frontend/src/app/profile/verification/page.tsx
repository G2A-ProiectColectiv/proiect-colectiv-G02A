import { Suspense } from "react";

import { VerificationView } from "@/features/verification/views/VerificationView";
import { Spinner } from "@/shared/components/Spinner";

// Afiseaza pagina de verificare a proprietarului.
export default function VerificationPage() {
  return (
    <Suspense fallback={<Spinner size="lg" />}>
      <VerificationView />
    </Suspense>
  );
}
