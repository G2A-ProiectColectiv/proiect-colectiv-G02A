import type { Metadata } from "next";

import { PrivacyPolicyView } from "@/features/legal/views/PrivacyPolicyView";

export const metadata: Metadata = {
  title: "Politica de confidențialitate",
  description:
    "Informații privind prelucrarea documentelor de verificare pe platforma KeySwap.",
};

// Afiseaza pagina publica de confidentialitate.
export default function PrivacyPage() {
  return <PrivacyPolicyView />;
}
