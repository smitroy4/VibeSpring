import { useState } from "react";
import { useProjectStore } from "../store/useProjectStore";
import { useEnums } from "../hooks/useEnums";
import {
  Card,
  Checkbox,
  DangerButton,
  ErrorBanner,
  Field,
  PrimaryButton,
  SecondaryButton,
  Select,
  TextInput,
} from "../components/ui";
import type {
  DtoDefinition,
  DtoField,
  MappingDefinition,
  RepositoryDefinition,
  RepositoryMethod,
  ServiceDefinition,
} from "../types/metadata";
import ValidatePanel from "../components/ValidatePanel";

export default function ServicesEditor() {
  const project = useProjectStore((s) => s.project);
  const setProject = useProjectStore((s) => s.setProject);
  const error = useProjectStore((s) => s.error);
  const enums = useEnums();

  const [dtoIndex, setDtoIndex] = useState(0);
  const [repoIndex, setRepoIndex] = useState(0);
  const [serviceIndex, setServiceIndex] = useState(0);
  const [mappingIndex, setMappingIndex] = useState(0);

  if (!project) {
    return (
      <div className="rounded-lg bg-white p-6 text-slate-500 ring-1 ring-slate-200">
        No project loaded.
      </div>
    );
  }

  const dtoKindOptions = enums?.DtoKind ?? [];

  const patchDtos = (dtos: DtoDefinition[]) => setProject({ ...project, dtos });
  const patchRepos = (repositories: RepositoryDefinition[]) =>
    setProject({ ...project, repositories });
  const patchServices = (services: ServiceDefinition[]) => setProject({ ...project, services });
  const patchMappings = (mappings: MappingDefinition[]) => setProject({ ...project, mappings });

  const dto = project.dtos[dtoIndex];
  const repo = project.repositories[repoIndex];
  const service = project.services[serviceIndex];
  const mapping = project.mappings[mappingIndex];

  const addDto = () => {
    patchDtos([...project.dtos, { entity: "", kind: "CUSTOM", fields: [] }]);
    setDtoIndex(project.dtos.length);
  };

  const updateDto = (patch: Partial<DtoDefinition>) => {
    if (!dto) return;
    patchDtos(project.dtos.map((d, i) => (i === dtoIndex ? { ...d, ...patch } : d)));
  };

  const updateDtoField = (fi: number, patch: Partial<DtoField>) => {
    if (!dto) return;
    patchDtos(
      project.dtos.map((d, i) =>
        i === dtoIndex
          ? { ...d, fields: d.fields.map((f, j) => (j === fi ? { ...f, ...patch } : f)) }
          : d,
      ),
    );
  };

  const removeDto = (index: number) => {
    patchDtos(project.dtos.filter((_, i) => i !== index));
    setDtoIndex(Math.max(0, index - 1));
  };

  const addRepo = () => {
    patchRepos([...project.repositories, { entity: "", customMethods: [] }]);
    setRepoIndex(project.repositories.length);
  };

  const updateRepo = (patch: Partial<RepositoryDefinition>) => {
    if (!repo) return;
    patchRepos(
      project.repositories.map((r, i) => (i === repoIndex ? { ...r, ...patch } : r)),
    );
  };

  const updateRepoMethod = (mi: number, patch: Partial<RepositoryMethod>) => {
    if (!repo) return;
    patchRepos(
      project.repositories.map((r, i) =>
        i === repoIndex
          ? {
              ...r,
              customMethods: r.customMethods.map((m, j) => (j === mi ? { ...m, ...patch } : m)),
            }
          : r,
      ),
    );
  };

  const addRepoMethod = () => {
    if (!repo) return;
    patchRepos(
      project.repositories.map((r, i) =>
        i === repoIndex
          ? {
              ...r,
              customMethods: [
                ...r.customMethods,
                { name: "", returnType: "", parameters: [], nativeQuery: false, paginated: false },
              ],
            }
          : r,
      ),
    );
  };

  const removeRepo = (index: number) => {
    patchRepos(project.repositories.filter((_, i) => i !== index));
    setRepoIndex(Math.max(0, index - 1));
  };

  const addService = () => {
    patchServices([...project.services, { entity: "", queries: [] }]);
    setServiceIndex(project.services.length);
  };

  const updateService = (patch: Partial<ServiceDefinition>) => {
    if (!service) return;
    patchServices(
      project.services.map((s, i) => (i === serviceIndex ? { ...s, ...patch } : s)),
    );
  };

  const removeService = (index: number) => {
    patchServices(project.services.filter((_, i) => i !== index));
    setServiceIndex(Math.max(0, index - 1));
  };

  const addMapping = () => {
    patchMappings([...project.mappings, { entity: "", dto: "", ignoreUpdateFields: [] }]);
    setMappingIndex(project.mappings.length);
  };

  const updateMapping = (patch: Partial<MappingDefinition>) => {
    if (!mapping) return;
    patchMappings(
      project.mappings.map((m, i) => (i === mappingIndex ? { ...m, ...patch } : m)),
    );
  };

  const removeMapping = (index: number) => {
    patchMappings(project.mappings.filter((_, i) => i !== index));
    setMappingIndex(Math.max(0, index - 1));
  };

  return (
    <div className="space-y-6">
      <ErrorBanner message={error} />

      <Card title="DTOs">
        <div className="mb-4 flex flex-wrap items-center gap-2">
          {project.dtos.map((d, i) => (
            <button
              key={`${d.name ?? "dto"}-${i}`}
              type="button"
              onClick={() => setDtoIndex(i)}
              className={`rounded-md px-3 py-1.5 text-sm font-medium ${
                i === dtoIndex
                  ? "bg-indigo-600 text-white"
                  : "bg-slate-100 text-slate-700 hover:bg-slate-200"
              }`}
            >
              {d.name || `DTO ${i + 1}`}
            </button>
          ))}
          <PrimaryButton onClick={addDto}>Add DTO</PrimaryButton>
        </div>
        {dto && (
          <div className="rounded-md bg-slate-50 p-4 ring-1 ring-slate-200">
            <div className="grid grid-cols-3 gap-3">
              <Field label="Name">
                <TextInput
                  value={dto.name ?? ""}
                  onChange={(e) => updateDto({ name: e.target.value })}
                />
              </Field>
              <Field label="Entity">
                <Select
                  value={dto.entity}
                  onChange={(e) => updateDto({ entity: e.target.value })}
                >
                  <option value="">Select...</option>
                  {project.entities.map((e) => (
                    <option key={e.name} value={e.name}>
                      {e.name}
                    </option>
                  ))}
                </Select>
              </Field>
              <Field label="Kind">
                <Select
                  value={dto.kind}
                  onChange={(e) => updateDto({ kind: e.target.value as never })}
                >
                  {dtoKindOptions.map((k) => (
                    <option key={k} value={k}>
                      {k}
                    </option>
                  ))}
                </Select>
              </Field>
            </div>
            <div className="mt-3">
              <h4 className="mb-2 text-xs font-semibold uppercase tracking-wide text-slate-500">
                Fields (empty = derive from entity)
              </h4>
              <div className="space-y-2">
                {dto.fields.map((f, fi) => (
                  <div key={fi} className="flex items-center gap-2">
                    <TextInput
                      placeholder="Source field"
                      value={f.source}
                      onChange={(e) => updateDtoField(fi, { source: e.target.value })}
                    />
                    <TextInput
                      placeholder="Target name"
                      value={f.targetName ?? ""}
                      onChange={(e) => updateDtoField(fi, { targetName: e.target.value })}
                    />
                    <Checkbox
                      label="Ignored"
                      checked={f.ignored}
                      onChange={(ignored) => updateDtoField(fi, { ignored })}
                    />
                    <DangerButton
                      onClick={() =>
                        updateDto({ fields: dto.fields.filter((_, j) => j !== fi) })
                      }
                    >
                      Remove
                    </DangerButton>
                  </div>
                ))}
              </div>
              <div className="mt-2">
                <SecondaryButton
                  onClick={() => updateDto({ fields: [...dto.fields, { source: "", ignored: false }] })}
                >
                  Add field
                </SecondaryButton>
              </div>
            </div>
            <div className="mt-3 flex justify-end">
              <DangerButton onClick={() => removeDto(dtoIndex)}>Remove DTO</DangerButton>
            </div>
          </div>
        )}
      </Card>

      <Card title="Repositories">
        <div className="mb-4 flex flex-wrap items-center gap-2">
          {project.repositories.map((r, i) => (
            <button
              key={`${r.name ?? "repo"}-${i}`}
              type="button"
              onClick={() => setRepoIndex(i)}
              className={`rounded-md px-3 py-1.5 text-sm font-medium ${
                i === repoIndex
                  ? "bg-indigo-600 text-white"
                  : "bg-slate-100 text-slate-700 hover:bg-slate-200"
              }`}
            >
              {r.name || `Repository ${i + 1}`}
            </button>
          ))}
          <PrimaryButton onClick={addRepo}>Add repository</PrimaryButton>
        </div>
        {repo && (
          <div className="rounded-md bg-slate-50 p-4 ring-1 ring-slate-200">
            <div className="grid grid-cols-2 gap-3">
              <Field label="Entity">
                <Select
                  value={repo.entity}
                  onChange={(e) => updateRepo({ entity: e.target.value })}
                >
                  <option value="">Select...</option>
                  {project.entities.map((e) => (
                    <option key={e.name} value={e.name}>
                      {e.name}
                    </option>
                  ))}
                </Select>
              </Field>
              <Field label="Name">
                <TextInput
                  value={repo.name ?? ""}
                  onChange={(e) => updateRepo({ name: e.target.value })}
                />
              </Field>
            </div>
            <div className="mt-3">
              <h4 className="mb-2 text-xs font-semibold uppercase tracking-wide text-slate-500">
                Custom methods
              </h4>
              <div className="space-y-2">
                {repo.customMethods.map((m, mi) => (
                  <div key={mi} className="rounded bg-white p-3 ring-1 ring-slate-200">
                    <div className="grid grid-cols-3 gap-2">
                      <TextInput
                        placeholder="Method name"
                        value={m.name}
                        onChange={(e) => updateRepoMethod(mi, { name: e.target.value })}
                      />
                      <TextInput
                        placeholder="Return type"
                        value={m.returnType}
                        onChange={(e) => updateRepoMethod(mi, { returnType: e.target.value })}
                      />
                      <TextInput
                        placeholder="Query (optional)"
                        value={m.query ?? ""}
                        onChange={(e) => updateRepoMethod(mi, { query: e.target.value })}
                      />
                    </div>
                    <div className="mt-2 flex items-center gap-4">
                      <Checkbox
                        label="Native query"
                        checked={m.nativeQuery}
                        onChange={(nativeQuery) => updateRepoMethod(mi, { nativeQuery })}
                      />
                      <Checkbox
                        label="Paginated"
                        checked={m.paginated}
                        onChange={(paginated) => updateRepoMethod(mi, { paginated })}
                      />
                      <DangerButton
                        onClick={() =>
                          updateRepo({
                            customMethods: repo.customMethods.filter((_, j) => j !== mi),
                          })
                        }
                      >
                        Remove
                      </DangerButton>
                    </div>
                  </div>
                ))}
              </div>
              <div className="mt-2">
                <SecondaryButton onClick={addRepoMethod}>Add method</SecondaryButton>
              </div>
            </div>
            <div className="mt-3 flex justify-end">
              <DangerButton onClick={() => removeRepo(repoIndex)}>Remove repository</DangerButton>
            </div>
          </div>
        )}
      </Card>

      <Card title="Services">
        <div className="mb-4 flex flex-wrap items-center gap-2">
          {project.services.map((s, i) => (
            <button
              key={`${s.name ?? "service"}-${i}`}
              type="button"
              onClick={() => setServiceIndex(i)}
              className={`rounded-md px-3 py-1.5 text-sm font-medium ${
                i === serviceIndex
                  ? "bg-indigo-600 text-white"
                  : "bg-slate-100 text-slate-700 hover:bg-slate-200"
              }`}
            >
              {s.name || `Service ${i + 1}`}
            </button>
          ))}
          <PrimaryButton onClick={addService}>Add service</PrimaryButton>
        </div>
        {service && (
          <div className="rounded-md bg-slate-50 p-4 ring-1 ring-slate-200">
            <div className="grid grid-cols-2 gap-3">
              <Field label="Entity">
                <Select
                  value={service.entity}
                  onChange={(e) => updateService({ entity: e.target.value })}
                >
                  <option value="">Select...</option>
                  {project.entities.map((e) => (
                    <option key={e.name} value={e.name}>
                      {e.name}
                    </option>
                  ))}
                </Select>
              </Field>
              <Field label="Name">
                <TextInput
                  value={service.name ?? ""}
                  onChange={(e) => updateService({ name: e.target.value })}
                />
              </Field>
            </div>
            <div className="mt-3">
              <h4 className="mb-2 text-xs font-semibold uppercase tracking-wide text-slate-500">
                Exposed queries
              </h4>
              <div className="flex flex-wrap gap-2">
                {project.queries.map((q) => {
                  const selected = service.queries.includes(q.name);
                  return (
                    <Checkbox
                      key={q.name}
                      label={q.name}
                      checked={selected}
                      onChange={(on) =>
                        updateService({
                          queries: on
                            ? [...service.queries, q.name]
                            : service.queries.filter((n) => n !== q.name),
                        })
                      }
                    />
                  );
                })}
              </div>
            </div>
            <div className="mt-3 flex justify-end">
              <DangerButton onClick={() => removeService(serviceIndex)}>Remove service</DangerButton>
            </div>
          </div>
        )}
      </Card>

      <Card title="Mappings">
        <div className="mb-4 flex flex-wrap items-center gap-2">
          {project.mappings.map((m, i) => (
            <button
              key={`${m.entity}-${m.dto}-${i}`}
              type="button"
              onClick={() => setMappingIndex(i)}
              className={`rounded-md px-3 py-1.5 text-sm font-medium ${
                i === mappingIndex
                  ? "bg-indigo-600 text-white"
                  : "bg-slate-100 text-slate-700 hover:bg-slate-200"
              }`}
            >
              {m.entity || "?"} → {m.dto || "?"}
            </button>
          ))}
          <PrimaryButton onClick={addMapping}>Add mapping</PrimaryButton>
        </div>
        {mapping && (
          <div className="rounded-md bg-slate-50 p-4 ring-1 ring-slate-200">
            <div className="grid grid-cols-2 gap-3">
              <Field label="Entity">
                <Select
                  value={mapping.entity}
                  onChange={(e) => updateMapping({ entity: e.target.value })}
                >
                  <option value="">Select...</option>
                  {project.entities.map((e) => (
                    <option key={e.name} value={e.name}>
                      {e.name}
                    </option>
                  ))}
                </Select>
              </Field>
              <Field label="DTO">
                <Select
                  value={mapping.dto}
                  onChange={(e) => updateMapping({ dto: e.target.value })}
                >
                  <option value="">Select...</option>
                  {project.dtos.map((d) => (
                    <option key={d.name ?? d.entity} value={d.name ?? d.entity}>
                      {d.name ?? d.entity}
                    </option>
                  ))}
                </Select>
              </Field>
            </div>
            <div className="mt-3">
              <Field label="Ignore update fields (comma separated)">
                <TextInput
                  value={mapping.ignoreUpdateFields.join(", ")}
                  onChange={(e) =>
                    updateMapping({
                      ignoreUpdateFields: e.target.value
                        .split(",")
                        .map((s) => s.trim())
                        .filter(Boolean),
                    })
                  }
                />
              </Field>
            </div>
            <div className="mt-3 flex justify-end">
              <DangerButton onClick={() => removeMapping(mappingIndex)}>Remove mapping</DangerButton>
            </div>
          </div>
        )}
      </Card>

      <ValidatePanel />
    </div>
  );
}
