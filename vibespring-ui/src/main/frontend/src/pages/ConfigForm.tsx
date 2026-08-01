import { useProjectStore } from "../store/useProjectStore";
import { useEnums } from "../hooks/useEnums";
import { Card, Checkbox, ErrorBanner, Field, Select, TextInput } from "../components/ui";
import ValidatePanel from "../components/ValidatePanel";

export default function ConfigForm() {
  const project = useProjectStore((s) => s.project);
  const setProject = useProjectStore((s) => s.setProject);
  const error = useProjectStore((s) => s.error);
  const enums = useEnums();

  if (!project) {
    return (
      <div className="rounded-lg bg-white p-6 text-slate-500 ring-1 ring-slate-200">
        No project loaded. Create or open a project first.
      </div>
    );
  }

  const featureOptions = enums?.ProjectFeature ?? [];
  const vendorOptions = enums?.DatabaseVendor ?? [];
  const ddlAutoOptions = enums?.DdlAuto ?? [];

  const update = (patch: Partial<typeof project>) => {
    setProject({ ...project, ...patch });
  };

  const updateConfig = (patch: Partial<typeof project.config>) => {
    update({ config: { ...project.config, ...patch } });
  };

  const updateDatabase = (patch: Partial<typeof project.config.database>) => {
    updateConfig({ database: { ...project.config.database, ...patch } });
  };

  const updateWeb = (patch: Partial<typeof project.config.web>) => {
    updateConfig({ web: { ...project.config.web, ...patch } });
  };

  const updateBuild = (patch: Partial<typeof project.config.build>) => {
    updateConfig({ build: { ...project.config.build, ...patch } });
  };

  const toggleFeature = (feature: string) => {
    const has = project.features.includes(feature as never);
    update({
      features: has
        ? project.features.filter((f) => f !== feature)
        : [...project.features, feature as never],
    });
  };

  return (
    <div className="space-y-6">
      <ErrorBanner message={error} />

      <Card title="Project">
        <div className="grid grid-cols-2 gap-4">
          <Field label="Name">
            <TextInput
              value={project.name}
              onChange={(e) => update({ name: e.target.value })}
            />
          </Field>
          <Field label="Description">
            <TextInput
              value={project.description ?? ""}
              onChange={(e) => update({ description: e.target.value })}
            />
          </Field>
          <Field label="Group ID">
            <TextInput
              value={project.groupId}
              onChange={(e) => update({ groupId: e.target.value })}
            />
          </Field>
          <Field label="Artifact ID">
            <TextInput
              value={project.artifactId}
              onChange={(e) => update({ artifactId: e.target.value })}
            />
          </Field>
          <Field label="Version">
            <TextInput
              value={project.version}
              onChange={(e) => update({ version: e.target.value })}
            />
          </Field>
          <Field label="Base package">
            <TextInput
              value={project.basePackage}
              onChange={(e) => update({ basePackage: e.target.value })}
            />
          </Field>
        </div>
      </Card>

      <Card title="Features">
        <div className="grid grid-cols-3 gap-3">
          {featureOptions.map((feature) => (
            <Checkbox
              key={feature}
              label={feature}
              checked={project.features.includes(feature as never)}
              onChange={() => toggleFeature(feature)}
            />
          ))}
        </div>
      </Card>

      <Card title="Database">
        <div className="grid grid-cols-2 gap-4">
          <Field label="Vendor">
            <Select
              value={project.config.database.vendor}
              onChange={(e) => updateDatabase({ vendor: e.target.value as never })}
            >
              {vendorOptions.map((v) => (
                <option key={v} value={v}>
                  {v}
                </option>
              ))}
            </Select>
          </Field>
          <Field label="DDL auto">
            <Select
              value={project.config.database.ddlAuto}
              onChange={(e) => updateDatabase({ ddlAuto: e.target.value as never })}
            >
              {ddlAutoOptions.map((v) => (
                <option key={v} value={v}>
                  {v}
                </option>
              ))}
            </Select>
          </Field>
          <Field label="JDBC URL">
            <TextInput
              value={project.config.database.url ?? ""}
              onChange={(e) => updateDatabase({ url: e.target.value })}
            />
          </Field>
          <Field label="Username">
            <TextInput
              value={project.config.database.username ?? ""}
              onChange={(e) => updateDatabase({ username: e.target.value })}
            />
          </Field>
          <Field label="Password">
            <TextInput
              value={project.config.database.password ?? ""}
              onChange={(e) => updateDatabase({ password: e.target.value })}
            />
          </Field>
          <div className="flex items-end">
            <Checkbox
              label="Show SQL"
              checked={project.config.database.showSql}
              onChange={(showSql) => updateDatabase({ showSql })}
            />
          </div>
        </div>
      </Card>

      <Card title="Web">
        <div className="grid grid-cols-2 gap-4">
          <Field label="Context path">
            <TextInput
              value={project.config.web.contextPath ?? ""}
              onChange={(e) => updateWeb({ contextPath: e.target.value })}
            />
          </Field>
          <Field label="Server port">
            <TextInput
              type="number"
              value={project.config.web.serverPort}
              onChange={(e) =>
                updateWeb({ serverPort: Number(e.target.value) || 0 })
              }
            />
          </Field>
          <div className="flex items-end">
            <Checkbox
              label="Enable CORS"
              checked={project.config.web.corsEnabled}
              onChange={(corsEnabled) => updateWeb({ corsEnabled })}
            />
          </div>
        </div>
      </Card>

      <Card title="Build">
        <div className="grid grid-cols-2 gap-4">
          <Field label="Java version">
            <TextInput
              value={project.config.build.javaVersion}
              onChange={(e) => updateBuild({ javaVersion: e.target.value })}
            />
          </Field>
          <Field label="Spring Boot version">
            <TextInput
              value={project.config.build.springBootVersion}
              onChange={(e) => updateBuild({ springBootVersion: e.target.value })}
            />
          </Field>
        </div>
      </Card>

      <ValidatePanel />
    </div>
  );
}
