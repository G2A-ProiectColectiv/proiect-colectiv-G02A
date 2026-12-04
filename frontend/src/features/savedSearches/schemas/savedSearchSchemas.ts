import { z } from "zod";

export const SEARCH_NAME_MAX_LENGTH = 100;

export const savedSearchSchema = z.object({
  name: z
    .string()
    .trim()
    .min(1, "Dă un nume căutării.")
    .max(SEARCH_NAME_MAX_LENGTH, `Cel mult ${SEARCH_NAME_MAX_LENGTH} de caractere.`),
  frequency: z.enum(["INSTANT", "DAILY", "WEEKLY", "OFF"]),
});

export type SavedSearchFormValues = z.infer<typeof savedSearchSchema>;
