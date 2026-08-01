import { NavLink, Navigate, Route, Routes } from "react-router-dom";
import { useEffect } from "react";
import Dashboard from "./pages/Dashboard";
import ConfigForm from "./pages/ConfigForm";
import EntitiesEditor from "./pages/EntitiesEditor";
import QueriesEditor from "./pages/QueriesEditor";
import ServicesEditor from "./pages/ServicesEditor";
import GenerateView from "./pages/GenerateView";
import { useProjectStore } from "./store/useProjectStore";
import ValidateButton from "./components/ValidateButton";

const navClass = ({ isActive }: { isActive: boolean }) =>
  `px-3 py-2 rounded-md text-sm font-medium ${
    isActive ? "bg-slate-800 text-white" : "text-slate-300 hover:bg-slate-700 hover:text-white"
  }`;

export default function App() {
  const loadProjects = useProjectStore((s) => s.loadProjects);

  useEffect(() => {
    loadProjects();
  }, [loadProjects]);

  return (
    <div className="min-h-screen bg-slate-100 text-slate-900">
      <header className="bg-slate-900 text-white shadow">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3">
          <div className="flex items-center space-x-1">
            <span className="mr-3 text-lg font-bold">VibeSpring</span>
            <NavLink to="/" className={navClass} end>
              Dashboard
            </NavLink>
            <NavLink to="/config" className={navClass}>
              Config
            </NavLink>
            <NavLink to="/entities" className={navClass}>
              Entities
            </NavLink>
            <NavLink to="/queries" className={navClass}>
              Queries
            </NavLink>
            <NavLink to="/services" className={navClass}>
              Services
            </NavLink>
            <NavLink to="/generate" className={navClass}>
              Generate
            </NavLink>
          </div>
          <ValidateButton />
        </div>
      </header>
      <main className="mx-auto max-w-7xl px-4 py-6">
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/config" element={<ConfigForm />} />
          <Route path="/entities" element={<EntitiesEditor />} />
          <Route path="/queries" element={<QueriesEditor />} />
          <Route path="/services" element={<ServicesEditor />} />
          <Route path="/generate" element={<GenerateView />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  );
}
