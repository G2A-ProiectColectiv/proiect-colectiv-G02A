"use client";

import { Polyline } from "react-leaflet";
import styles from "./RouteLayer.module.css";

export interface RouteLayerProps {
  /** Punctele traseului, `[latitudine, longitudine]`. */
  points: [number, number][];
}

/** Desenează traseul ales. Se pune doar ca element copil în `Map`. */
export function RouteLayer({ points }: RouteLayerProps) {
  if (points.length < 2) return null;

  // `className` se citește doar la crearea liniei; `key` recreează linia pentru un traseu nou.
  return (
    <Polyline
      key={`${points[0].join(",")}-${points[points.length - 1].join(",")}-${points.length}`}
      positions={points}
      className={styles.route}
      interactive={false}
    />
  );
}
