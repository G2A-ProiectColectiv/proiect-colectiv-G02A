/** Linkuri oficiale Google Maps, fără cheie de API (HARTA-07, HARTA-09). */

export function searchUrl(lat: number, lng: number): string {
  return `https://www.google.com/maps/search/?api=1&query=${lat},${lng}`;
}

export function directionsUrl(lat: number, lng: number): string {
  return `https://www.google.com/maps/dir/?api=1&destination=${lat},${lng}`;
}

export type GoogleTravelMode = "walking" | "bicycling" | "driving";

/** Direcții cu origine, destinație și mod de deplasare (TRASEU-06). */
export function routeDirectionsUrl(
  origin: [number, number],
  destination: [number, number],
  travelMode: GoogleTravelMode = "walking",
): string {
  const params = new URLSearchParams({
    api: "1",
    origin: `${origin[0]},${origin[1]}`,
    destination: `${destination[0]},${destination[1]}`,
    travelmode: travelMode,
  });
  return `https://www.google.com/maps/dir/?${params.toString()}`;
}
