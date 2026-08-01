import { useEffect, useState } from "react";
import { fetchEnums, type EnumCatalog } from "../api/client";

export function useEnums(): EnumCatalog | null {
  const [enums, setEnums] = useState<EnumCatalog | null>(null);

  useEffect(() => {
    let cancelled = false;
    fetchEnums()
      .then((catalog) => {
        if (!cancelled) setEnums(catalog);
      })
      .catch(() => {
        if (!cancelled) setEnums({});
      });
    return () => {
      cancelled = true;
    };
  }, []);

  return enums;
}
