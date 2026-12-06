import { z } from "zod";

// Valideaza datele introduse in formularul de raportare.
export const reportSchema = z.object({
  reason: z.enum(
    [
      "FAKE_OR_MISLEADING",
      "SUSPECTED_FRAUD",
      "DUPLICATE",
      "OFFENSIVE",
      "PHOTOS_NOT_MATCHING",
      "ALREADY_RENTED_OR_UNAVAILABLE",
      "OTHER",
    ],
    {
      message: "Selectează un motiv pentru raportare.",
    }
  ),

  comment: z
    .string()
    .trim()
    .max(500, "Comentariul poate avea maximum 500 de caractere.")
    .optional(),
});

export type ReportFormValues = z.infer<typeof reportSchema>;
