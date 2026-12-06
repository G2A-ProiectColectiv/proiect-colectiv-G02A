import { z } from "zod";
import { BLOCK_REASONS, type BlockReason } from "@/shared/types/moderation";

const reasonField = z.enum(BLOCK_REASONS as [BlockReason, ...BlockReason[]], {
  error: "Alege un motiv.",
});

/** Blocarea: motiv obligatoriu, comentariu optional de cel mult 500 de caractere. */
export const blockContentSchema = z.object({
  reason: reasonField,
  comment: z.string().trim().max(500, "Comentariul poate avea maximum 500 de caractere."),
});

/** Stergerea: motiv obligatoriu. */
export const deleteContentSchema = z.object({
  reason: reasonField,
});

export type BlockContentFormValues = z.infer<typeof blockContentSchema>;
export type DeleteContentFormValues = z.infer<typeof deleteContentSchema>;

/** Optiunile de sortare; prima e cea implicita (si nu apare in URL). Campurile sunt cele din API. */
export const ADMIN_LISTING_SORT_OPTIONS = [
  { value: "createdAt,desc", label: "Cele mai noi" },
  { value: "createdAt,asc", label: "Cele mai vechi" },
  { value: "title,asc", label: "Titlu (A-Z)" },
  { value: "title,desc", label: "Titlu (Z-A)" },
  { value: "price,asc", label: "Preț crescător" },
  { value: "price,desc", label: "Preț descrescător" },
] as const;

export const DEFAULT_ADMIN_LISTING_SORT = ADMIN_LISTING_SORT_OPTIONS[0].value;

/** Toate statusurile, inclusiv BLOCKED si DELETED. */
export const ADMIN_LISTING_STATUSES = [
  "ACTIVE",
  "RENTED",
  "UNAVAILABLE",
  "BLOCKED",
  "DELETED",
] as const;

/** Filtrele listei, asa cum stau in URL. O valoare invalida se ignora (vezi `parseFilters`). */
export const adminListingsFiltersSchema = z.object({
  title: z.string().trim().max(100).optional(),
  owner: z.string().trim().max(100).optional(),
  city: z.string().trim().max(100).optional(),
  status: z.enum(ADMIN_LISTING_STATUSES).optional(),
  hasOpenReports: z.literal("true")
    .transform(() => true as const)
    .optional(),
  sort: z
    .enum(ADMIN_LISTING_SORT_OPTIONS.map((option) => option.value) as [string, ...string[]])
    .optional(),
});

export type AdminListingsFilters = Partial<z.infer<typeof adminListingsFiltersSchema>>;
