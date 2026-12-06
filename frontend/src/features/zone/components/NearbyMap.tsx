"use client";

import { divIcon } from "leaflet";
import { useMemo } from "react";
import { Marker } from "react-leaflet";
import { Map } from "@/shared/map";
import { getCategoryMeta } from "../constants/categories";
import type { CategorizedPlace } from "../types";
import { FitToRoute } from "./FitToRoute";
import { RouteLayer } from "./RouteLayer";
import styles from "./NearbyMap.module.css";

const MAP_ZOOM = 15;
const ATTRIBUTIONS = ["Rute: OpenRouteService"];

export interface NearbyMapProps {
  position: [number, number];
  priceLabel: string;
  /** Locurile din categoriile bifate. */
  places: CategorizedPlace[];
  selectedPlaceId: number | null;
  onSelectPlace: (place: CategorizedPlace) => void;
  /** Traseul decodat; gol cât timp nu este ales niciun loc. */
  routePoints: [number, number][];
}

function escapeHtml(text: string): string {
  return text
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

/** Pinul locuinței, cu prețul (ca în lista de anunțuri). */
function listingIcon(priceLabel: string) {
  return divIcon({
    className: styles.listingIcon,
    html: `<span class="${styles.price}">${escapeHtml(priceLabel)}</span>`,
    iconSize: [0, 0],
    iconAnchor: [0, 0],
  });
}

/** Punct colorat după categorie; locul ales devine un pin mai mare, cu numele lui. */
function placeIcon(place: CategorizedPlace, selected: boolean) {
  const color = getCategoryMeta(place.category).color;

  if (selected) {
    return divIcon({
      className: styles.placeIcon,
      html:
        `<span class="${styles.label}">${escapeHtml(place.name)}</span>` +
        `<span class="${styles.pin}" style="--pin-color:${color}"></span>`,
      iconSize: [28, 36],
      iconAnchor: [14, 36],
    });
  }

  return divIcon({
    className: styles.placeIcon,
    html: `<span class="${styles.dot}" style="--pin-color:${color}"></span>`,
    iconSize: [18, 18],
    iconAnchor: [9, 9],
  });
}

/**
 * Harta din „În apropiere” (TRASEU-01): locuința, locurile din categoriile bifate și traseul
 * până la locul ales. Se încarcă doar în browser, prin `next/dynamic` din `NearbyExplorer`.
 */
export function NearbyMap({
  position,
  priceLabel,
  places,
  selectedPlaceId,
  onSelectPlace,
  routePoints,
}: NearbyMapProps) {
  const homeIcon = useMemo(() => listingIcon(priceLabel), [priceLabel]);
  const placePoints = useMemo<[number, number][]>(
    () => places.map((place) => [place.latitude, place.longitude]),
    [places],
  );

  return (
    <Map
      center={position}
      zoom={MAP_ZOOM}
      scrollWheelZoom={false}
      ariaLabel="Locuința și locurile din apropiere pe hartă"
      attributions={ATTRIBUTIONS}
    >
      <RouteLayer points={routePoints} />

      {places.map((place) => {
        const selected = place.id === selectedPlaceId;
        return (
          <Marker
            key={`${place.id}-${selected ? "on" : "off"}`}
            position={[place.latitude, place.longitude]}
            icon={placeIcon(place, selected)}
            title={place.name}
            alt={place.name}
            zIndexOffset={selected ? 1000 : 0}
            eventHandlers={{ click: () => onSelectPlace(place) }}
          />
        );
      })}

      <Marker
        position={position}
        icon={homeIcon}
        title="Locuința"
        alt="Locuința"
        keyboard={false}
        zIndexOffset={2000}
      />

      <FitToRoute origin={position} routePoints={routePoints} placePoints={placePoints} />
    </Map>
  );
}
