import type { Metadata } from "next";

import { HowWeVerifyView } from "@/features/legal/views/HowWeVerifyView";

export const metadata: Metadata = {
  title: "Cum verificăm anunțurile",
  description:
    "Află cum sunt verificate identitatea proprietarilor și proprietățile publicate pe platformă.",
};

// Afiseaza pagina publica despre procesul de verificare.
export default function HowWeVerifyPage() {
  return <HowWeVerifyView />;
}
