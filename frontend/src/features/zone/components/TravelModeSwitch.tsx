import { TRAVEL_MODES, TRAVEL_MODE_META } from "../constants/categories";
import type { TravelMode } from "../types";
import { getTravelModeIconPaths } from "../utils/categoryIcons";
import { ZoneIcon } from "./ZoneIcon";
import styles from "./TravelModeSwitch.module.css";

export interface TravelModeSwitchProps {
  value: TravelMode;
  onChange: (mode: TravelMode) => void;
}

/** Pe jos / Bicicletă / Mașină (TRASEU-05). */
export function TravelModeSwitch({ value, onChange }: TravelModeSwitchProps) {
  return (
    <div className={styles.wrapper}>
      <span className={styles.caption} id="travel-mode-label">
        Cum ajungi
      </span>
      <div className={styles.switch} role="radiogroup" aria-labelledby="travel-mode-label">
        {TRAVEL_MODES.map((mode) => {
          const active = mode === value;
          return (
            <button
              key={mode}
              type="button"
              role="radio"
              aria-checked={active}
              className={[styles.option, active ? styles.active : ""].join(" ")}
              onClick={() => onChange(mode)}
            >
              <ZoneIcon paths={getTravelModeIconPaths(mode)} size={16} />
              {TRAVEL_MODE_META[mode].label}
            </button>
          );
        })}
      </div>
    </div>
  );
}
