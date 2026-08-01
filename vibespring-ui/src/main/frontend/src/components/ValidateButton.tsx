import { useState } from "react";
import { validateProject } from "../api/client";
import { useProjectStore } from "../store/useProjectStore";

export default function ValidateButton() {
  const project = useProjectStore((s) => s.project);
  const setValidation = useProjectStore((s) => s.setValidation);
  const setError = useProjectStore((s) => s.setError);
  const [running, setRunning] = useState(false);

  const handleValidate = async () => {
    if (!project) return;
    setRunning(true);
    setError(null);
    try {
      const result = await validateProject(project);
      setValidation(result);
    } catch (e) {
      setError((e as Error).message);
      setValidation(null);
    } finally {
      setRunning(false);
    }
  };

  return (
    <div className="flex items-center space-x-3">
      <button
        type="button"
        onClick={handleValidate}
        disabled={!project || running}
        className="rounded-md bg-emerald-600 px-3 py-2 text-sm font-medium text-white shadow-sm hover:bg-emerald-700 disabled:opacity-50"
      >
        {running ? "Validating..." : "Validate"}
      </button>
    </div>
  );
}
