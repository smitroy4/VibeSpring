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
import type { Filter, Pagination, QueryDefinition, SortField } from "../types/metadata";
import ValidatePanel from "../components/ValidatePanel";

const EMPTY_QUERY = (): QueryDefinition => ({
  name: "",
  entity: "",
  filters: [],
  sort: [],
  pagination: { enabled: false, defaultPageSize: 20, maxPageSize: 100 },
});

const EMPTY_FILTER = (): Filter => ({
  field: "",
  operator: "EQUALS",
});

const EMPTY_SORT = (): SortField => ({
  field: "",
  direction: "ASC",
});

export default function QueriesEditor() {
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

  const queries = project.queries;
  const query = queries[selectedIndex];
  const operatorOptions = enums?.QueryOperator ?? [];

  const entityFields = (entityName: string) => {
    const entity = project.entities.find((e) => e.name === entityName);
    return entity ? entity.fields.map((f) => f.name) : [];
  };

  const updateQueries = (updated: QueryDefinition[]) => {
    setProject({ ...project, queries: updated });
  };

  const updateQuery = (patch: Partial<QueryDefinition>) => {
    if (!query) return;
    updateQueries(queries.map((q, i) => (i === selectedIndex ? { ...q, ...patch } : q)));
  };

  const updatePagination = (patch: Partial<Pagination>) => {
    if (!query) return;
    updateQuery({ pagination: { ...query.pagination, ...patch } });
  };

  const addQuery = () => {
    updateQueries([...queries, EMPTY_QUERY()]);
    setSelectedIndex(queries.length);
  };

  const removeQuery = (index: number) => {
    updateQueries(queries.filter((_, i) => i !== index));
    setSelectedIndex(Math.max(0, index - 1));
  };

  const addFilter = () => {
    if (!query) return;
    updateQuery({ filters: [...query.filters, EMPTY_FILTER()] });
  };

  const updateFilter = (index: number, patch: Partial<Filter>) => {
    if (!query) return;
    updateQuery({
      filters: query.filters.map((f, i) => (i === index ? { ...f, ...patch } : f)),
    });
  };

  const removeFilter = (index: number) => {
    if (!query) return;
    updateQuery({ filters: query.filters.filter((_, i) => i !== index) });
  };

  const addSort = () => {
    if (!query) return;
    updateQuery({ sort: [...query.sort, EMPTY_SORT()] });
  };

  const updateSort = (index: number, patch: Partial<SortField>) => {
    if (!query) return;
    updateQuery({ sort: query.sort.map((s, i) => (i === index ? { ...s, ...patch } : s)) });
  };

  const removeSort = (index: number) => {
    if (!query) return;
    updateQuery({ sort: query.sort.filter((_, i) => i !== index) });
  };

  const needsValue = (operator: string) =>
    !["IS_NULL", "IS_NOT_NULL"].includes(operator);

  return (
    <div className="space-y-6">
      <ErrorBanner message={error} />

      <Card title="Queries">
        <div className="flex flex-wrap items-center gap-2">
          {queries.map((q, i) => (
            <button
              key={`${q.name}-${i}`}
              type="button"
              onClick={() => setSelectedIndex(i)}
              className={`rounded-md px-3 py-1.5 text-sm font-medium ${
                i === selectedIndex
                  ? "bg-indigo-600 text-white"
                  : "bg-slate-100 text-slate-700 hover:bg-slate-200"
              }`}
            >
              {q.name || `Query ${i + 1}`}
            </button>
          ))}
          <PrimaryButton onClick={addQuery}>Add query</PrimaryButton>
        </div>
      </Card>

      {query && (
        <>
          <Card title="Query definition">
            <div className="grid grid-cols-2 gap-4">
              <Field label="Name">
                <TextInput
                  value={query.name}
                  onChange={(e) => updateQuery({ name: e.target.value })}
                />
              </Field>
              <Field label="Entity">
                <Select
                  value={query.entity}
                  onChange={(e) => updateQuery({ entity: e.target.value })}
                >
                  <option value="">Select...</option>
                  {project.entities.map((e) => (
                    <option key={e.name} value={e.name}>
                      {e.name}
                    </option>
                  ))}
                </Select>
              </Field>
            </div>
            <div className="mt-4">
              <DangerButton onClick={() => removeQuery(selectedIndex)}>Remove query</DangerButton>
            </div>
          </Card>

          <Card title="Filters">
            <div className="space-y-3">
              {query.filters.map((filter, fi) => {
                const fields = entityFields(query.entity);
                return (
                  <div key={fi} className="flex items-center gap-2">
                    <Select
                      value={filter.field}
                      onChange={(e) => updateFilter(fi, { field: e.target.value })}
                    >
                      <option value="">Field...</option>
                      {fields.map((f) => (
                        <option key={f} value={f}>
                          {f}
                        </option>
                      ))}
                    </Select>
                    <Select
                      value={filter.operator}
                      onChange={(e) => updateFilter(fi, { operator: e.target.value as never })}
                    >
                      {operatorOptions.map((o) => (
                        <option key={o} value={o}>
                          {o}
                        </option>
                      ))}
                    </Select>
                    {needsValue(filter.operator) && (
                      <TextInput
                        placeholder="Value"
                        value={filter.value ?? ""}
                        onChange={(e) => updateFilter(fi, { value: e.target.value })}
                      />
                    )}
                    <DangerButton onClick={() => removeFilter(fi)}>Remove</DangerButton>
                  </div>
                );
              })}
            </div>
            <div className="mt-3">
              <SecondaryButton onClick={addFilter}>Add filter</SecondaryButton>
            </div>
          </Card>

          <Card title="Default sort">
            <div className="space-y-3">
              {query.sort.map((sort, si) => (
                <div key={si} className="flex items-center gap-2">
                  <Select
                    value={sort.field}
                    onChange={(e) => updateSort(si, { field: e.target.value })}
                  >
                    <option value="">Field...</option>
                    {entityFields(query.entity).map((f) => (
                      <option key={f} value={f}>
                        {f}
                      </option>
                    ))}
                  </Select>
                  <Select
                    value={sort.direction}
                    onChange={(e) => updateSort(si, { direction: e.target.value as never })}
                  >
                    <option value="ASC">ASC</option>
                    <option value="DESC">DESC</option>
                  </Select>
                  <DangerButton onClick={() => removeSort(si)}>Remove</DangerButton>
                </div>
              ))}
            </div>
            <div className="mt-3">
              <SecondaryButton onClick={addSort}>Add sort field</SecondaryButton>
            </div>
          </Card>

          <Card title="Pagination">
            <div className="flex flex-wrap items-center gap-6">
              <Checkbox
                label="Enabled"
                checked={query.pagination.enabled}
                onChange={(enabled) => updatePagination({ enabled })}
              />
              <Field label="Default page size">
                <TextInput
                  type="number"
                  value={query.pagination.defaultPageSize}
                  onChange={(e) =>
                    updatePagination({ defaultPageSize: Number(e.target.value) || 0 })
                  }
                />
              </Field>
              <Field label="Max page size">
                <TextInput
                  type="number"
                  value={query.pagination.maxPageSize}
                  onChange={(e) => updatePagination({ maxPageSize: Number(e.target.value) || 0 })}
                />
              </Field>
            </div>
          </Card>
        </>
      )}

      <ValidatePanel />
    </div>
  );
}
