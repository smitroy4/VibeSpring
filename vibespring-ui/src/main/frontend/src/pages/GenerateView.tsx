import { useState } from "react";
import { generateProject } from "../api/client";
import { useProjectStore } from "../store/useProjectStore";
import { useEnums } from "../hooks/useEnums";
import { Card, Checkbox, DangerButton, ErrorBanner, Field, PrimaryButton, Select, TextInput } from "../components/ui";
import type { SecurityRule } from "../types/metadata";
import ValidatePanel from "../components/ValidatePanel";

export default function GenerateView() {
  const project = useProjectStore((s) => s.project);
  const setProject = useProjectStore((s) => s.setProject);
  const error = useProjectStore((s) => s.error);
  const setError = useProjectStore((s) => s.setError);
  const enums = useEnums();

  const [running, setRunning] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

  if (!project) {
    return (
      <div className="rounded-lg bg-white p-6 text-slate-500 ring-1 ring-slate-200">
        No project loaded.
      </div>
    );
  }

  const authOptions = enums?.AuthenticationMode ?? [];
  const httpMethodOptions = enums?.HttpMethod ?? [];

  const updateSecurity = (patch: Partial<typeof project.security>) => {
    setProject({ ...project, security: { ...project.security, ...patch } });
  };

  const updateRule = (index: number, patch: Partial<SecurityRule>) => {
    updateSecurity({
      rules: project.security.rules.map((r, i) => (i === index ? { ...r, ...patch } : r)),
    });
  };

  const toggleOperation = (index: number, method: string) => {
    const rule = project.security.rules[index];
    const has = rule.operations.includes(method as never);
    updateRule(index, {
      operations: has ? rule.operations.filter((o) => o !== method) : [...rule.operations, method as never],
    });
  };

  const handleGenerate = async () => {
    setRunning(true);
    setMessage(null);
    setError(null);
    try {
      const blob = await generateProject(project);
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = `${project.artifactId || project.name}.zip`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      URL.revokeObjectURL(url);
      setMessage("Project downloaded.");
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setRunning(false);
    }
  };

  return (
    <div className="space-y-6">
      <ErrorBanner message={error} />
      {message && (
        <div className="rounded-md bg-emerald-50 px-4 py-3 text-sm text-emerald-800 ring-1 ring-emerald-200">
          {message}
        </div>
      )}

      <Card title="Generate project">
        <p className="mb-4 text-sm text-slate-600">
          Compile the current metadata into a downloadable Spring Boot project. Any blocking
          validation errors must be fixed first.
        </p>
        <PrimaryButton onClick={handleGenerate} disabled={running || !project}>
          {running ? "Generating..." : "Generate & download ZIP"}
        </PrimaryButton>
      </Card>

      <Card title="Project security">
        <div className="grid grid-cols-2 gap-4">
          <Field label="Enabled">
            <Select
              value={project.security.enabled ? "true" : "false"}
              onChange={(e) => updateSecurity({ enabled: e.target.value === "true" })}
            >
              <option value="false">Disabled</option>
              <option value="true">Enabled</option>
            </Select>
          </Field>
          <Field label="Authentication">
            <Select
              value={project.security.authentication}
              onChange={(e) => updateSecurity({ authentication: e.target.value as never })}
            >
              {authOptions.map((a) => (
                <option key={a} value={a}>
                  {a}
                </option>
              ))}
            </Select>
          </Field>
        </div>
      </Card>

      <Card title="Access rules">
        <div className="space-y-4">
          {project.security.rules.map((rule, ri) => (
            <div key={ri} className="rounded-md bg-slate-50 p-4 ring-1 ring-slate-200">
              <div className="grid grid-cols-2 gap-3">
                <Field label="Entity (blank = project-wide)">
                  <Select
                    value={rule.entity ?? ""}
                    onChange={(e) => updateRule(ri, { entity: e.target.value })}
                  >
                    <option value="">(all)</option>
                    {project.entities.map((e) => (
                      <option key={e.name} value={e.name}>
                        {e.name}
                      </option>
                    ))}
                  </Select>
                </Field>
                <Field label="Roles (comma separated)">
                  <TextInput
                    value={rule.roles.join(", ")}
                    onChange={(e) =>
                      updateRule(ri, {
                        roles: e.target.value
                          .split(",")
                          .map((r) => r.trim())
                          .filter(Boolean),
                      })
                    }
                  />
                </Field>
              </div>
              <div className="mt-3 flex flex-wrap items-center gap-4">
                <span className="text-xs font-medium uppercase text-slate-500">Operations:</span>
                {httpMethodOptions.map((m) => (
                  <Checkbox
                    key={m}
                    label={m}
                    checked={rule.operations.includes(m as never)}
                    onChange={() => toggleOperation(ri, m)}
                  />
                ))}
                <DangerButton
                  onClick={() =>
                    updateSecurity({
                      rules: project.security.rules.filter((_, i) => i !== ri),
                    })
                  }
                >
                  Remove
                </DangerButton>
              </div>
            </div>
          ))}
        </div>
        <div className="mt-4">
          <PrimaryButton
            onClick={() =>
              updateSecurity({
                rules: [...project.security.rules, { operations: [], roles: [] }],
              })
            }
          >
            Add rule
          </PrimaryButton>
        </div>
      </Card>

      <ValidatePanel />
    </div>
  );
}
