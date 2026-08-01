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
  Entity,
  Field as FieldDef,
  IndexDefinition,
  Relationship,
  SecurityRule,
  ValidationRule,
} from "../types/metadata";
import ValidatePanel from "../components/ValidatePanel";

const EMPTY_FIELD = (): FieldDef => ({
  name: "",
  type: "STRING",
  primaryKey: false,
  idGeneration: "NONE",
  nullable: true,
  unique: false,
  indexed: false,
  validations: [],
});

const EMPTY_RELATIONSHIP = (): Relationship => ({
  name: "",
  type: "MANY_TO_ONE",
  targetEntity: "",
  owning: true,
  cascade: [],
  fetch: "LAZY",
  orphanRemoval: false,
});

const EMPTY_INDEX = (): IndexDefinition => ({
  columns: [],
  unique: false,
});

const EMPTY_RULE = (): SecurityRule => ({
  operations: [],
  roles: [],
});

export default function EntitiesEditor() {
  const project = useProjectStore((s) => s.project);
  const setProject = useProjectStore((s) => s.setProject);
  const error = useProjectStore((s) => s.error);
  const enums = useEnums();

  const [selectedIndex, setSelectedIndex] = useState<number>(0);

  if (!project) {
    return (
      <div className="rounded-lg bg-white p-6 text-slate-500 ring-1 ring-slate-200">
        No project loaded.
      </div>
    );
  }

  const entities = project.entities;
  const entity = entities[selectedIndex];
  const fieldTypeOptions = enums?.FieldType ?? [];
  const idGenOptions = enums?.IdGenerationType ?? [];
  const relTypeOptions = enums?.RelationshipType ?? [];
  const cascadeOptions = enums?.CascadeType ?? [];
  const fetchOptions = enums?.FetchType ?? [];
  const ruleTypeOptions = enums?.ValidationRuleType ?? [];
  const httpMethodOptions = enums?.HttpMethod ?? [];

  const updateEntity = (index: number, patch: Partial<Entity>) => {
    const updated = entities.map((e, i) => (i === index ? { ...e, ...patch } : e));
    setProject({ ...project, entities: updated });
  };

  const addEntity = () => {
    const name = `Entity${entities.length + 1}`;
    const updated: Entity = {
      name,
      auditable: false,
      softDelete: false,
      optimisticLocking: false,
      fields: [],
      relationships: [],
      indexes: [],
      security: [],
    };
    setProject({ ...project, entities: [...entities, updated] });
    setSelectedIndex(entities.length);
  };

  const removeEntity = (index: number) => {
    const updated = entities.filter((_, i) => i !== index);
    setProject({ ...project, entities: updated });
    setSelectedIndex(Math.max(0, index - 1));
  };

  const addField = () => {
    const updated = entities.map((e, i) =>
      i === selectedIndex ? { ...e, fields: [...e.fields, EMPTY_FIELD()] } : e,
    );
    setProject({ ...project, entities: updated });
  };

  const updateField = (fieldIndex: number, patch: Partial<FieldDef>) => {
    const updated = entities.map((e, i) =>
      i === selectedIndex
        ? {
            ...e,
            fields: e.fields.map((f, j) => (j === fieldIndex ? { ...f, ...patch } : f)),
          }
        : e,
    );
    setProject({ ...project, entities: updated });
  };

  const removeField = (fieldIndex: number) => {
    const updated = entities.map((e, i) =>
      i === selectedIndex
        ? { ...e, fields: e.fields.filter((_, j) => j !== fieldIndex) }
        : e,
    );
    setProject({ ...project, entities: updated });
  };

  const updateValidation = (fieldIndex: number, ruleIndex: number, patch: Partial<ValidationRule>) => {
    const updated = entities.map((e, i) =>
      i === selectedIndex
        ? {
            ...e,
            fields: e.fields.map((f, j) =>
              j === fieldIndex
                ? {
                    ...f,
                    validations: f.validations.map((r, k) =>
                      k === ruleIndex ? { ...r, ...patch } : r,
                    ),
                  }
                : f,
            ),
          }
        : e,
    );
    setProject({ ...project, entities: updated });
  };

  const addValidation = (fieldIndex: number) => {
    const updated = entities.map((e, i) =>
      i === selectedIndex
        ? {
            ...e,
            fields: e.fields.map((f, j) =>
              j === fieldIndex
                ? { ...f, validations: [...f.validations, { type: "NOT_NULL" as const, parameters: {} }] }
                : f,
            ),
          }
        : e,
    );
    setProject({ ...project, entities: updated });
  };

  const removeValidation = (fieldIndex: number, ruleIndex: number) => {
    const updated = entities.map((e, i) =>
      i === selectedIndex
        ? {
            ...e,
            fields: e.fields.map((f, j) =>
              j === fieldIndex
                ? { ...f, validations: f.validations.filter((_, k) => k !== ruleIndex) }
                : f,
            ),
          }
        : e,
    );
    setProject({ ...project, entities: updated });
  };

  const addRelationship = () => {
    const updated = entities.map((e, i) =>
      i === selectedIndex ? { ...e, relationships: [...e.relationships, EMPTY_RELATIONSHIP()] } : e,
    );
    setProject({ ...project, entities: updated });
  };

  const updateRelationship = (relIndex: number, patch: Partial<Relationship>) => {
    const updated = entities.map((e, i) =>
      i === selectedIndex
        ? {
            ...e,
            relationships: e.relationships.map((r, j) => (j === relIndex ? { ...r, ...patch } : r)),
          }
        : e,
    );
    setProject({ ...project, entities: updated });
  };

  const removeRelationship = (relIndex: number) => {
    const updated = entities.map((e, i) =>
      i === selectedIndex
        ? { ...e, relationships: e.relationships.filter((_, j) => j !== relIndex) }
        : e,
    );
    setProject({ ...project, entities: updated });
  };

  const addIndex = () => {
    const updated = entities.map((e, i) =>
      i === selectedIndex ? { ...e, indexes: [...e.indexes, EMPTY_INDEX()] } : e,
    );
    setProject({ ...project, entities: updated });
  };

  const updateIndex = (indexIdx: number, patch: Partial<IndexDefinition>) => {
    const updated = entities.map((e, i) =>
      i === selectedIndex
        ? {
            ...e,
            indexes: e.indexes.map((idx, j) => (j === indexIdx ? { ...idx, ...patch } : idx)),
          }
        : e,
    );
    setProject({ ...project, entities: updated });
  };

  const removeIndex = (indexIdx: number) => {
    const updated = entities.map((e, i) =>
      i === selectedIndex ? { ...e, indexes: e.indexes.filter((_, j) => j !== indexIdx) } : e,
    );
    setProject({ ...project, entities: updated });
  };

  const addRule = () => {
    const updated = entities.map((e, i) =>
      i === selectedIndex ? { ...e, security: [...e.security, EMPTY_RULE()] } : e,
    );
    setProject({ ...project, entities: updated });
  };

  const updateRule = (ruleIndex: number, patch: Partial<SecurityRule>) => {
    const updated = entities.map((e, i) =>
      i === selectedIndex
        ? { ...e, security: e.security.map((r, j) => (j === ruleIndex ? { ...r, ...patch } : r)) }
        : e,
    );
    setProject({ ...project, entities: updated });
  };

  const removeRule = (ruleIndex: number) => {
    const updated = entities.map((e, i) =>
      i === selectedIndex ? { ...e, security: e.security.filter((_, j) => j !== ruleIndex) } : e,
    );
    setProject({ ...project, entities: updated });
  };

  const toggleCascade = (relIndex: number, cascade: string) => {
    if (!entity) return;
    const rel = entity.relationships[relIndex];
    const has = rel.cascade.includes(cascade as never);
    updateRelationship(relIndex, {
      cascade: has ? rel.cascade.filter((c) => c !== cascade) : [...rel.cascade, cascade as never],
    });
  };

  const toggleOperation = (ruleIndex: number, method: string) => {
    if (!entity) return;
    const rule = entity.security[ruleIndex];
    const has = rule.operations.includes(method as never);
    updateRule(ruleIndex, {
      operations: has ? rule.operations.filter((o) => o !== method) : [...rule.operations, method as never],
    });
  };

  if (!entity) {
    return (
      <div className="space-y-6">
        <ErrorBanner message={error} />
        <Card title="Entities">
          <p className="mb-4 text-sm text-slate-500">No entities defined yet.</p>
          <PrimaryButton onClick={addEntity}>Add entity</PrimaryButton>
        </Card>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <ErrorBanner message={error} />

      <Card title="Entities">
        <div className="flex flex-wrap items-center gap-2">
          {entities.map((e, i) => (
            <button
              key={`${e.name}-${i}`}
              type="button"
              onClick={() => setSelectedIndex(i)}
              className={`rounded-md px-3 py-1.5 text-sm font-medium ${
                i === selectedIndex
                  ? "bg-indigo-600 text-white"
                  : "bg-slate-100 text-slate-700 hover:bg-slate-200"
              }`}
            >
              {e.name}
            </button>
          ))}
          <PrimaryButton onClick={addEntity}>Add entity</PrimaryButton>
        </div>
      </Card>

      <Card title={`Entity: ${entity.name}`}>
        <div className="grid grid-cols-2 gap-4">
          <Field label="Name">
            <TextInput
              value={entity.name}
              onChange={(e) => updateEntity(selectedIndex, { name: e.target.value })}
            />
          </Field>
          <Field label="Table name">
            <TextInput
              value={entity.tableName ?? ""}
              onChange={(e) => updateEntity(selectedIndex, { tableName: e.target.value })}
            />
          </Field>
          <Field label="Schema">
            <TextInput
              value={entity.schema ?? ""}
              onChange={(e) => updateEntity(selectedIndex, { schema: e.target.value })}
            />
          </Field>
          <Field label="Comment">
            <TextInput
              value={entity.comment ?? ""}
              onChange={(e) => updateEntity(selectedIndex, { comment: e.target.value })}
            />
          </Field>
          <div className="col-span-2 flex space-x-6">
            <Checkbox
              label="Auditable"
              checked={entity.auditable}
              onChange={(auditable) => updateEntity(selectedIndex, { auditable })}
            />
            <Checkbox
              label="Soft delete"
              checked={entity.softDelete}
              onChange={(softDelete) => updateEntity(selectedIndex, { softDelete })}
            />
            <Checkbox
              label="Optimistic locking"
              checked={entity.optimisticLocking}
              onChange={(optimisticLocking) => updateEntity(selectedIndex, { optimisticLocking })}
            />
          </div>
        </div>
        <div className="mt-4">
          <DangerButton onClick={() => removeEntity(selectedIndex)}>Remove entity</DangerButton>
        </div>
      </Card>

      <Card title="Fields">
        <div className="space-y-4">
          {entity.fields.map((field, fi) => (
            <div key={fi} className="rounded-md bg-slate-50 p-4 ring-1 ring-slate-200">
              <div className="grid grid-cols-4 gap-3">
                <Field label="Name">
                  <TextInput
                    value={field.name}
                    onChange={(e) => updateField(fi, { name: e.target.value })}
                  />
                </Field>
                <Field label="Type">
                  <Select
                    value={field.type}
                    onChange={(e) => updateField(fi, { type: e.target.value as never })}
                  >
                    {fieldTypeOptions.map((t) => (
                      <option key={t} value={t}>
                        {t}
                      </option>
                    ))}
                  </Select>
                </Field>
                <Field label="Column name">
                  <TextInput
                    value={field.columnName ?? ""}
                    onChange={(e) => updateField(fi, { columnName: e.target.value })}
                  />
                </Field>
                <Field label="ID generation">
                  <Select
                    value={field.idGeneration}
                    onChange={(e) => updateField(fi, { idGeneration: e.target.value as never })}
                  >
                    {idGenOptions.map((t) => (
                      <option key={t} value={t}>
                        {t}
                      </option>
                    ))}
                  </Select>
                </Field>
              </div>
              <div className="mt-3 flex flex-wrap items-center gap-4">
                <Checkbox
                  label="Primary key"
                  checked={field.primaryKey}
                  onChange={(primaryKey) => updateField(fi, { primaryKey })}
                />
                <Checkbox
                  label="Nullable"
                  checked={field.nullable}
                  onChange={(nullable) => updateField(fi, { nullable })}
                />
                <Checkbox
                  label="Unique"
                  checked={field.unique}
                  onChange={(unique) => updateField(fi, { unique })}
                />
                <Checkbox
                  label="Indexed"
                  checked={field.indexed}
                  onChange={(indexed) => updateField(fi, { indexed })}
                />
                {field.type === "ENUM" && (
                  <Field label="Enum type">
                    <TextInput
                      value={field.enumType ?? ""}
                      onChange={(e) => updateField(fi, { enumType: e.target.value })}
                    />
                  </Field>
                )}
                <Field label="Length">
                  <TextInput
                    type="number"
                    value={field.length ?? ""}
                    onChange={(e) =>
                      updateField(fi, { length: e.target.value ? Number(e.target.value) : undefined })
                    }
                  />
                </Field>
              </div>

              <div className="mt-3">
                <h4 className="mb-2 text-xs font-semibold uppercase tracking-wide text-slate-500">
                  Validations
                </h4>
                <div className="space-y-2">
                  {field.validations.map((rule, vi) => (
                    <div key={vi} className="flex items-center space-x-2">
                      <Select
                        value={rule.type}
                        onChange={(e) =>
                          updateValidation(fi, vi, { type: e.target.value as never })
                        }
                      >
                        {ruleTypeOptions.map((t) => (
                          <option key={t} value={t}>
                            {t}
                          </option>
                        ))}
                      </Select>
                      <TextInput
                        placeholder='Parameters (e.g. {"min":1,"max":10})'
                        value={JSON.stringify(rule.parameters)}
                        onChange={(e) => {
                          try {
                            updateValidation(fi, vi, { parameters: JSON.parse(e.target.value) });
                          } catch {
                            // keep last valid parameters while typing
                          }
                        }}
                      />
                      <DangerButton onClick={() => removeValidation(fi, vi)}>Remove</DangerButton>
                    </div>
                  ))}
                </div>
                <div className="mt-2">
                  <SecondaryButton onClick={() => addValidation(fi)}>Add validation</SecondaryButton>
                </div>
              </div>

              <div className="mt-3 flex justify-end">
                <DangerButton onClick={() => removeField(fi)}>Remove field</DangerButton>
              </div>
            </div>
          ))}
        </div>
        <div className="mt-4">
          <PrimaryButton onClick={addField}>Add field</PrimaryButton>
        </div>
      </Card>

      <Card title="Relationships">
        <div className="space-y-4">
          {entity.relationships.map((rel, ri) => (
            <div key={ri} className="rounded-md bg-slate-50 p-4 ring-1 ring-slate-200">
              <div className="grid grid-cols-3 gap-3">
                <Field label="Name">
                  <TextInput
                    value={rel.name}
                    onChange={(e) => updateRelationship(ri, { name: e.target.value })}
                  />
                </Field>
                <Field label="Type">
                  <Select
                    value={rel.type}
                    onChange={(e) => updateRelationship(ri, { type: e.target.value as never })}
                  >
                    {relTypeOptions.map((t) => (
                      <option key={t} value={t}>
                        {t}
                      </option>
                    ))}
                  </Select>
                </Field>
                <Field label="Target entity">
                  <Select
                    value={rel.targetEntity}
                    onChange={(e) => updateRelationship(ri, { targetEntity: e.target.value })}
                  >
                    <option value="">Select...</option>
                    {entities.map((e) => (
                      <option key={e.name} value={e.name}>
                        {e.name}
                      </option>
                    ))}
                  </Select>
                </Field>
                <Field label="Mapped by">
                  <TextInput
                    value={rel.mappedBy ?? ""}
                    onChange={(e) => updateRelationship(ri, { mappedBy: e.target.value })}
                  />
                </Field>
                <Field label="Join column">
                  <TextInput
                    value={rel.joinColumn ?? ""}
                    onChange={(e) => updateRelationship(ri, { joinColumn: e.target.value })}
                  />
                </Field>
                <Field label="Fetch">
                  <Select
                    value={rel.fetch}
                    onChange={(e) => updateRelationship(ri, { fetch: e.target.value as never })}
                  >
                    {fetchOptions.map((t) => (
                      <option key={t} value={t}>
                        {t}
                      </option>
                    ))}
                  </Select>
                </Field>
              </div>
              <div className="mt-3 flex flex-wrap items-center gap-4">
                <Checkbox
                  label="Owning"
                  checked={rel.owning}
                  onChange={(owning) => updateRelationship(ri, { owning })}
                />
                <Checkbox
                  label="Orphan removal"
                  checked={rel.orphanRemoval}
                  onChange={(orphanRemoval) => updateRelationship(ri, { orphanRemoval })}
                />
                <div className="flex items-center gap-2">
                  <span className="text-xs font-medium uppercase text-slate-500">Cascade:</span>
                  {cascadeOptions.map((c) => (
                    <Checkbox
                      key={c}
                      label={c}
                      checked={rel.cascade.includes(c as never)}
                      onChange={() => toggleCascade(ri, c)}
                    />
                  ))}
                </div>
              </div>
              <div className="mt-3 flex justify-end">
                <DangerButton onClick={() => removeRelationship(ri)}>Remove relationship</DangerButton>
              </div>
            </div>
          ))}
        </div>
        <div className="mt-4">
          <PrimaryButton onClick={addRelationship}>Add relationship</PrimaryButton>
        </div>
      </Card>

      <Card title="Indexes">
        <div className="space-y-4">
          {entity.indexes.map((index, ii) => (
            <div key={ii} className="flex items-center gap-3 rounded-md bg-slate-50 p-4 ring-1 ring-slate-200">
              <div className="flex-1">
                <TextInput
                  placeholder="Columns (comma separated)"
                  value={index.columns.join(", ")}
                  onChange={(e) =>
                    updateIndex(ii, {
                      columns: e.target.value
                        .split(",")
                        .map((c) => c.trim())
                        .filter(Boolean),
                    })
                  }
                />
              </div>
              <Checkbox
                label="Unique"
                checked={index.unique}
                onChange={(unique) => updateIndex(ii, { unique })}
              />
              <DangerButton onClick={() => removeIndex(ii)}>Remove</DangerButton>
            </div>
          ))}
        </div>
        <div className="mt-4">
          <PrimaryButton onClick={addIndex}>Add index</PrimaryButton>
        </div>
      </Card>

      <Card title="Entity security rules">
        <div className="space-y-4">
          {entity.security.map((rule, si) => (
            <div key={si} className="rounded-md bg-slate-50 p-4 ring-1 ring-slate-200">
              <div className="flex flex-wrap items-center gap-4">
                <span className="text-xs font-medium uppercase text-slate-500">Operations:</span>
                {httpMethodOptions.map((m) => (
                  <Checkbox
                    key={m}
                    label={m}
                    checked={rule.operations.includes(m as never)}
                    onChange={() => toggleOperation(si, m)}
                  />
                ))}
              </div>
              <div className="mt-3 flex items-center gap-2">
                <span className="text-xs font-medium uppercase text-slate-500">Roles:</span>
                <TextInput
                  placeholder="Roles (comma separated)"
                  value={rule.roles.join(", ")}
                  onChange={(e) =>
                    updateRule(si, {
                      roles: e.target.value
                        .split(",")
                        .map((r) => r.trim())
                        .filter(Boolean),
                    })
                  }
                />
                <DangerButton onClick={() => removeRule(si)}>Remove</DangerButton>
              </div>
            </div>
          ))}
        </div>
        <div className="mt-4">
          <PrimaryButton onClick={addRule}>Add security rule</PrimaryButton>
        </div>
      </Card>

      <ValidatePanel />
    </div>
  );
}
