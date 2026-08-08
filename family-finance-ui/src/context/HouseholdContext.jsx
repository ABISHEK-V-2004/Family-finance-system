import { createContext, useCallback, useContext, useState } from "react";

const HouseholdContext = createContext(null);

// The backend has no "create a family" endpoint - familyId is just a
// grouping key every service already accepts. This context is the single
// source of truth for which household the signed-in browser is viewing,
// shared by the sidebar picker and every page that fetches by familyId.
export function HouseholdProvider({ children }) {
  const [familyId, setFamilyIdState] = useState(() => {
    const stored = localStorage.getItem("ff_family_id");
    return stored ? Number(stored) : 1;
  });

  const setFamilyId = useCallback((id) => {
    const num = Number(id) || 1;
    localStorage.setItem("ff_family_id", String(num));
    setFamilyIdState(num);
  }, []);

  return (
    <HouseholdContext.Provider value={{ familyId, setFamilyId }}>
      {children}
    </HouseholdContext.Provider>
  );
}

export function useHousehold() {
  const ctx = useContext(HouseholdContext);
  if (!ctx) throw new Error("useHousehold must be used within HouseholdProvider");
  return ctx;
}
