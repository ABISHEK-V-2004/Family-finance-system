import { Navigate, Route, Routes } from "react-router-dom";
import { useAuth } from "./context/AuthContext";
import { HouseholdProvider, useHousehold } from "./context/HouseholdContext";
import ProtectedRoute from "./components/ProtectedRoute";
import Sidebar from "./components/Sidebar";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Dashboard from "./pages/Dashboard";
import FamilyMembers from "./pages/FamilyMembers";
import Transactions from "./pages/Transactions";
import Finance from "./pages/Finance";
import Reports from "./pages/Reports";

function SidebarConnected() {
  const { familyId, setFamilyId } = useHousehold();
  return <Sidebar familyId={familyId} onFamilyIdChange={setFamilyId} />;
}

function AppShell({ children }) {
  return (
    <div className="app-shell">
      <SidebarConnected />
      <main className="main">{children}</main>
    </div>
  );
}

export default function App() {
  const { ready } = useAuth();
  if (!ready) return null;

  return (
    <HouseholdProvider>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route
          path="/dashboard"
          element={
            <ProtectedRoute>
              <AppShell>
                <Dashboard />
              </AppShell>
            </ProtectedRoute>
          }
        />
        <Route
          path="/family"
          element={
            <ProtectedRoute>
              <AppShell>
                <FamilyMembers />
              </AppShell>
            </ProtectedRoute>
          }
        />
        <Route
          path="/transactions"
          element={
            <ProtectedRoute>
              <AppShell>
                <Transactions />
              </AppShell>
            </ProtectedRoute>
          }
        />
        <Route
          path="/finance"
          element={
            <ProtectedRoute>
              <AppShell>
                <Finance />
              </AppShell>
            </ProtectedRoute>
          }
        />
        <Route
          path="/reports"
          element={
            <ProtectedRoute>
              <AppShell>
                <Reports />
              </AppShell>
            </ProtectedRoute>
          }
        />

        <Route path="/" element={<Navigate to="/dashboard" replace />} />
        <Route path="*" element={<Navigate to="/dashboard" replace />} />
      </Routes>
    </HouseholdProvider>
  );
}
