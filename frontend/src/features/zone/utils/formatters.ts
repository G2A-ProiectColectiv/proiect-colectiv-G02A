const kmFormat = new Intl.NumberFormat("ro-RO", { maximumFractionDigits: 1 });

/** „620 m”, „1 km”, „1,3 km” */
export function formatDistance(meters: number): string {
  const rounded = meters < 100 ? Math.round(meters) : Math.round(meters / 10) * 10;
  if (rounded < 1000) return `${rounded} m`;
  return `${kmFormat.format(meters / 1000)} km`;
}

/** „rază 1 km”, „rază 1,5 km” */
export function formatRadius(meters: number): string {
  return `rază ${formatDistance(meters)}`;
}

/** Minute rotunjite, cel puțin 1. */
export function toMinutes(seconds: number): number {
  return Math.max(1, Math.round(seconds / 60));
}

/** „4 min” */
export function formatDuration(seconds: number): string {
  const minutes = toMinutes(seconds);
  if (minutes < 60) return `${minutes} min`;
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  return rest === 0 ? `${hours} h` : `${hours} h ${rest} min`;
}

/** Numărul cu substantivul la forma corectă: „un minut”, „3 minute”, „20 de minute”. */
function countWithNoun(count: number, one: string, few: string): string {
  if (count === 1) return one;
  const lastTwo = count % 100;
  const needsDe = count >= 20 && (lastTwo === 0 || lastTwo >= 20);
  return `${count} ${needsDe ? "de " : ""}${few}`;
}

/** „acum câteva secunde”, „acum 3 minute”, „acum o oră”, „acum 6 zile” */
export function formatRelativeTime(iso: string, now: number = Date.now()): string {
  const time = new Date(iso).getTime();
  if (Number.isNaN(time)) return "";

  const minutes = Math.floor(Math.max(0, now - time) / 60_000);
  if (minutes < 1) return "acum câteva secunde";
  if (minutes < 60) return `acum ${countWithNoun(minutes, "un minut", "minute")}`;

  const hours = Math.floor(minutes / 60);
  if (hours < 24) return `acum ${countWithNoun(hours, "o oră", "ore")}`;

  const days = Math.floor(hours / 24);
  if (days < 30) return `acum ${countWithNoun(days, "o zi", "zile")}`;

  const months = Math.floor(days / 30);
  if (months < 12) return `acum ${countWithNoun(months, "o lună", "luni")}`;

  return `acum ${countWithNoun(Math.floor(months / 12), "un an", "ani")}`;
}
