const time = new Intl.DateTimeFormat("ro-RO", { hour: "2-digit", minute: "2-digit" });
const weekday = new Intl.DateTimeFormat("ro-RO", { weekday: "short" });
const shortDate = new Intl.DateTimeFormat("ro-RO", { day: "numeric", month: "short" });
const longDate = new Intl.DateTimeFormat("ro-RO", {
  day: "numeric",
  month: "long",
  year: "numeric",
});

/** Câte zile calendaristice au trecut de la `date` până azi. */
function daysAgo(date: Date): number {
  const start = (value: Date) =>
    new Date(value.getFullYear(), value.getMonth(), value.getDate()).getTime();
  return Math.round((start(new Date()) - start(date)) / 86_400_000);
}

export function formatTime(iso: string): string {
  return time.format(new Date(iso));
}

/** Momentul din lista de conversații: „10:52”, „Ieri”, „lun.”, „2 nov.”. */
export function formatListTime(iso: string): string {
  const date = new Date(iso);
  const days = daysAgo(date);
  if (days <= 0) return time.format(date);
  if (days === 1) return "Ieri";
  return days < 7 ? weekday.format(date) : shortDate.format(date);
}

/** Separatorul de zi din firul de mesaje. */
export function formatDayLabel(iso: string): string {
  const date = new Date(iso);
  const days = daysAgo(date);
  if (days <= 0) return "Astăzi";
  return days === 1 ? "Ieri" : longDate.format(date);
}

/** `Avatar` cere prenume și nume; un cont șters primește „?”. */
export function splitDisplayName(displayName: string): { firstName: string; lastName: string } {
  if (displayName === "Utilizator șters") return { firstName: "", lastName: "" };
  const [firstName = "", ...rest] = displayName.trim().split(/\s+/);
  return { firstName, lastName: rest.at(-1) ?? "" };
}
