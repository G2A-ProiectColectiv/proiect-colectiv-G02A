"use client";

import { latLngBounds } from "leaflet";
import { useEffect } from "react";
import { useMap } from "react-leaflet";

export interface FitToRouteProps {
  /** Locuința. */
  origin: [number, number];
  /** Traseul ales; când lipsește, harta cuprinde locuința și locurile afișate. */
  routePoints: [number, number][];
  placePoints: [number, number][];
}

const FIT_OPTIONS = {
  padding: [36, 36] as [number, number],
  maxZoom: 17,
  // Fără animație: dacă harta se demontează în timpul ei, Leaflet aruncă „_leaflet_pos”.
  animate: false,
};

/** Potrivește harta pe locuință și traseu (TRASEU-07). Nu desenează nimic. */
export function FitToRoute({ origin, routePoints, placePoints }: FitToRouteProps) {
  const map = useMap();
  const points = routePoints.length > 1 ? routePoints : placePoints;
  // Cheie text: efectul rulează doar când se schimbă efectiv punctele, nu la fiecare randare.
  const key = JSON.stringify([origin, points]);

  useEffect(() => {
    const [home, targets] = JSON.parse(key) as [[number, number], [number, number][]];
    if (targets.length === 0) {
      map.setView(home, map.getZoom(), { animate: false });
      return;
    }
    map.fitBounds(latLngBounds([home, ...targets]), FIT_OPTIONS);
  }, [map, key]);

  return null;
}
