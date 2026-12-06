import polyline from "@mapbox/polyline";

/** Polilinia codificată primită de la server → puncte `[latitudine, longitudine]` pentru Leaflet. */
export function decodePolyline(encoded: string): [number, number][] {
  if (!encoded) return [];
  try {
    return polyline.decode(encoded) as [number, number][];
  } catch {
    return [];
  }
}
