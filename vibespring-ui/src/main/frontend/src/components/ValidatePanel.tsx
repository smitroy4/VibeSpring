import { useProjectStore } from "../store/useProjectStore";

const severityColor: Record<string, string> = {
  ERROR: "bg-red-50 text-red-800 ring-red-200",
  WARNING: "bg-amber-50 text-amber-800 ring-amber-200",
  INFO: "bg-sky-50 text-sky-800 ring-sky-200",
};

export default function ValidatePanel() {
  const validation = useProjectStore((s) => s.validation);

  if (!validation) return null;

  const errors = validation.issues.filter((i) => i.severity === "ERROR").length;

  return (
    <section className="mt-6 rounded-lg bg-white p-5 shadow-sm ring-1 ring-slate-200">
      <h2 className="mb-3 text-lg font-semibold">
        Validation{" "}
        <span
          className={`ml-2 rounded-full px-2 py-0.5 text-xs font-semibold ${
            validation.valid ? "bg-emerald-100 text-emerald-800" : "bg-red-100 text-red-800"
          }`}
        >
          {validation.valid ? "Valid" : `${errors} error${errors === 1 ? "" : "s"}`}
        </span>
      </h2>
      {validation.issues.length === 0 ? (
        <p className="text-sm text-slate-600">No issues found.</p>
      ) : (
        <ul className="space-y-2">
          {validation.issues.map((issue, index) => (
            <li
              key={index}
              className={`flex items-start space-x-2 rounded-md px-3 py-2 text-sm ring-1 ${severityColor[issue.severity] ?? severityColor.INFO}`}
            >
              <span className="mt-0.5 shrink-0 font-semibold uppercase">{issue.severity}</span>
              <span>
                <span className="font-mono text-xs">{issue.code}</span>
                <span className="ml-2">{issue.message}</span>
                {issue.path && (
                  <span className="block font-mono text-xs opacity-70">{issue.path}</span>
                )}
              </span>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
