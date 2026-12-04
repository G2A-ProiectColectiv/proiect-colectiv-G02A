"use client";

import { useQuery } from "@tanstack/react-query";
import { getSavedSearches } from "../api/savedSearchesApi";
import { savedSearchKeys } from "./savedSearchKeys";

export function useSavedSearches() {
  return useQuery({ queryKey: savedSearchKeys.all, queryFn: getSavedSearches });
}
