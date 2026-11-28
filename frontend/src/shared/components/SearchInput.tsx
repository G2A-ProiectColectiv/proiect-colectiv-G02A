"use client";

import { useEffect, useRef, useState } from "react";
import { useDebouncedValue } from "@/shared/hooks/useDebouncedValue";
import { Icon } from "./Icon";
import styles from "./SearchInput.module.css";

export interface SearchInputProps {
  /** `id` al campului; leaga eticheta de camp. */
  id: string;
  label: string;
  placeholder?: string;
  /** Valoarea de pornire (ex. cea din URL). Pentru a o schimba din afara, remonteaza componenta cu `key`. */
  defaultValue?: string;
  /** Apelat cu textul curatat, dupa ce utilizatorul nu a mai scris `debounceMs` milisecunde. */
  onSearch: (value: string) => void;
  debounceMs?: number;
}

/** Camp de cautare cu debounce: nu apeleaza `onSearch` la fiecare tasta, nici la montare. */
export function SearchInput({
  id,
  label,
  placeholder,
  defaultValue = "",
  onSearch,
  debounceMs,
}: SearchInputProps) {
  const [text, setText] = useState(defaultValue);
  const debounced = useDebouncedValue(text, debounceMs);
  const lastSent = useRef(defaultValue.trim());

  useEffect(() => {
    const next = debounced.trim();
    if (next === lastSent.current) return;
    lastSent.current = next;
    onSearch(next);
  }, [debounced, onSearch]);

  return (
    <div className={styles.field}>
      <label htmlFor={id} className={styles.label}>
        {label}
      </label>
      <div className={styles.box}>
        <span className={styles.searchIcon}>
          <Icon name="search" size={18} />
        </span>
        <input
          id={id}
          type="search"
          className={styles.input}
          value={text}
          placeholder={placeholder}
          autoComplete="off"
          onChange={(event) => setText(event.target.value)}
        />
        {text && (
          <button
            type="button"
            className={styles.clear}
            aria-label="Șterge textul căutat"
            onClick={() => setText("")}
          >
            <Icon name="x" size={16} />
          </button>
        )}
      </div>
    </div>
  );
}
