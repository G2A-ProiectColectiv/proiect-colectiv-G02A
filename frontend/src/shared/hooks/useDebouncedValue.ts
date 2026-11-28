"use client";

import { useEffect, useState } from "react";

const DEFAULT_DELAY_MS = 400;

/** Întoarce `value` abia după ce nu s-a mai schimbat `delay` milisecunde (ex. text scris într-o căutare). */
export function useDebouncedValue<T>(value: T, delay: number = DEFAULT_DELAY_MS): T {
  const [debounced, setDebounced] = useState(value);

  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delay);
    return () => clearTimeout(timer);
  }, [value, delay]);

  return debounced;
}
