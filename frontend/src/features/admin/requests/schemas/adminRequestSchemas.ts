import { z } from "zod";

/** Optiunile de sortare; prima e cea implicita (si nu apare in URL). Campurile sunt cele din API. */
export const ADMIN_REQUEST_SORT_OPTIONS = [
  { value: "createdAt,desc", label: "Cele mai noi" },
  { value: "createdAt,asc", label: "Cele mai vechi" },
  { value: "title,asc", label: "Titlu (A-Z)" },
  { value: "title,desc", label: "Titlu (Z-A)" },
  { value: "budgetMax,asc", label: "Buget crescător" },
  { value: "budgetMax,desc", label: "Buget descrescător" },
] as const;

export const DEFAULT_ADMIN_REQUEST_SORT = ADMIN_REQUEST_SORT_OPTIONS[0].value;

/** Toate statusurile, inclusiv BLOCKED si DELETED. */
export const ADMIN_REQUEST_STATUSES = ["ACTIVE", "FOUND", "CLOSED", "BLOCKED", "DELETED"] as const;

/** Filtrele listei, asa cum stau in URL. O valoare invalida se ignora (vezi `parseFilters`). */
export const adminRequestsFiltersSchema = z.object({
  title: z.string().trim().max(100).optional(),
  owner: z.string().trim().max(100).optional(),
  city: z.string().trim().max(100).optional(),
  status: z.enum(ADMIN_REQUEST_STATUSES).optional(),
  hasOpenReports: z.literal("true")
    .transform(() => true as const)
    .optional(),
  sort: z
    .enum(ADMIN_REQUEST_SORT_OPTIONS.map((option) => option.value) as [string, ...string[]])
    .optional(),
});

export type AdminRequestsFilters = Partial<z.infer<typeof adminRequestsFiltersSchema>>;
