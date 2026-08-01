import { useNavigate } from "react-router-dom";
import { useProjectStore } from "../store/useProjectStore";
import {
  Card,
  DangerButton,
  ErrorBanner,
  Field,
  PrimaryButton,
  SecondaryButton,
  TextInput,
} from "../components/ui";
import { useState } from "react";

export default function Dashboard() {
  const navigate = useNavigate();
  const { projects, loading, error, loadProjects, openProject, createDefault, remove, setError } =
    useProjectStore();
  const [name, setName] = useState("");

  const handleCreate = async () => {
    await createDefault();
    navigate("/config");
  };

  return (
    <div className="space-y-6">
      <Card title="Start a project">
        <div className="flex items-end space-x-3">
          <div className="flex-1">
            <Field label="New project name">
              <TextInput
                value={name}
                placeholder="my-api"
                onChange={(e) => setName(e.target.value)}
              />
            </Field>
          </div>
          <PrimaryButton onClick={handleCreate}>New project</PrimaryButton>
          <SecondaryButton onClick={() => navigate("/config")}>
            Open blank editor
          </SecondaryButton>
        </div>
      </Card>

      <ErrorBanner message={error} />

      <Card title="Saved projects">
        {loading ? (
          <p className="text-sm text-slate-500">Loading...</p>
        ) : projects.length === 0 ? (
          <p className="text-sm text-slate-500">
            No projects yet. Create one to get started.
          </p>
        ) : (
          <ul className="divide-y divide-slate-200">
            {projects.map((project) => (
              <li key={project.id} className="flex items-center justify-between py-3">
                <div>
                  <p className="font-medium">{project.name}</p>
                  <p className="font-mono text-xs text-slate-500">{project.id}</p>
                </div>
                <div className="flex items-center space-x-2">
                  <SecondaryButton onClick={() => openProject(project.id)}>
                    Open
                  </SecondaryButton>
                  <DangerButton
                    onClick={async () => {
                      await remove(project.id);
                      setError(null);
                      await loadProjects();
                    }}
                  >
                    Delete
                  </DangerButton>
                </div>
              </li>
            ))}
          </ul>
        )}
      </Card>
    </div>
  );
}
