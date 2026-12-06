export interface AdminMenuItem {
  label: string;
  href: string;
}

/*
 * Meniul panoului de administrare. Fiecare etapa adauga aici o intrare cand pagina ei exista:
 * "Anunturi" (2.2), "Cereri" (2.3), "Rapoarte" (2.4), "Verificari" (2.5).
 */
export const ADMIN_MENU: AdminMenuItem[] = [
  { label: "Utilizatori", href: "/admin/users" },
  { label: "Anunțuri", href: "/admin/listings" },
  { label: "Cereri", href: "/admin/requests" },
  { label: "Rapoarte", href: "/admin/reports" },
  { label: "Verificări", href: "/admin/verifications" },
];

/** `true` daca pagina exista in meniu, deci linkurile catre ea pot fi active. */
export function isAdminPageAvailable(href: string): boolean {
  return ADMIN_MENU.some((item) => item.href === href);
}
