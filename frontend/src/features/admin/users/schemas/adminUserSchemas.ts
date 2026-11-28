import { z } from "zod";

/** Optiunile de sortare; prima e cea implicita (si nu apare in URL). Campurile sunt cele din API. */
export const ADMIN_USER_SORT_OPTIONS = [
  { value: "createdAt,desc", label: "Cei mai noi" },
  { value: "createdAt,asc", label: "Cei mai vechi" },
  { value: "lastName,asc", label: "Nume (A-Z)" },
  { value: "lastName,desc", label: "Nume (Z-A)" },
  { value: "email,asc", label: "Email (A-Z)" },
  { value: "email,desc", label: "Email (Z-A)" },
] as const;

export const DEFAULT_ADMIN_USER_SORT = ADMIN_USER_SORT_OPTIONS[0].value;

/** Filtrele listei, asa cum stau in URL. O valoare invalida se ignora (vezi `parseFilters`). */
export const adminUsersFiltersSchema = z.object({
  search: z.string().trim().max(100).optional(),
  role: z.enum(["TENANT", "LANDLORD"]).optional(),
  sort: z
    .enum(ADMIN_USER_SORT_OPTIONS.map((option) => option.value) as [string, ...string[]])
    .optional(),
});

export type AdminUsersFilters = Partial<z.infer<typeof adminUsersFiltersSchema>>;

const emailField = z
  .string()
  .trim()
  .min(1, "Introdu adresa de email.")
  .pipe(z.email("Adresa de email nu este validă."));

/** Aceleasi reguli de telefon ca in profil: 07XXXXXXXX sau +407XXXXXXXX; campul poate ramane gol. */
const phoneField = z
  .string()
  .trim()
  .refine((value) => value === "" || /^(07\d{8}|\+407\d{8})$/.test(value), {
    message: "Introdu un număr valid (07XXXXXXXX sau +407XXXXXXXX).",
  });

/** Formularul de editare; rolul si parola nu se pot schimba de aici (ADM-07). */
export const editUserSchema = z.object({
  firstName: z.string().trim().min(1, "Introdu prenumele.").max(100, "Maximum 100 de caractere."),
  lastName: z.string().trim().min(1, "Introdu numele.").max(100, "Maximum 100 de caractere."),
  email: emailField,
  phone: phoneField,
  bio: z.string().trim().max(1000, "Descrierea poate avea maximum 1000 de caractere."),
});

export type EditUserFormValues = z.infer<typeof editUserSchema>;
