import { create } from "zustand";
import {
  deleteProject,
  defaultProject,
  getProject,
  listProjects,
  saveProject,
  type ProjectSummary,
  type ValidationResponse,
} from "../api/client";
import type { Project } from "../types/metadata";

interface ProjectState {
  projects: ProjectSummary[];
  currentId: string | null;
  project: Project | null;
  loading: boolean;
  dirty: boolean;
  error: string | null;
  validation: ValidationResponse | null;
  loadProjects: () => Promise<void>;
  openProject: (id: string) => Promise<void>;
  createDefault: () => Promise<void>;
  setProject: (project: Project) => void;
  save: () => Promise<void>;
  remove: (id: string) => Promise<void>;
  setValidation: (validation: ValidationResponse | null) => void;
  setError: (error: string | null) => void;
  setDirty: (dirty: boolean) => void;
}

export const useProjectStore = create<ProjectState>((set, get) => ({
  projects: [],
  currentId: null,
  project: null,
  loading: false,
  dirty: false,
  error: null,
  validation: null,

  loadProjects: async () => {
    set({ loading: true, error: null });
    try {
      const projects = await listProjects();
      set({ projects, loading: false });
    } catch (e) {
      set({ error: (e as Error).message, loading: false });
    }
  },

  openProject: async (id) => {
    set({ loading: true, error: null });
    try {
      const project = await getProject(id);
      set({
        project,
        currentId: id,
        dirty: false,
        validation: null,
        loading: false,
      });
    } catch (e) {
      set({ error: (e as Error).message, loading: false });
    }
  },

  createDefault: async () => {
    set({ loading: true, error: null });
    try {
      const project = await defaultProject();
      set({
        project,
        currentId: null,
        dirty: true,
        validation: null,
        loading: false,
      });
    } catch (e) {
      set({ error: (e as Error).message, loading: false });
    }
  },

  setProject: (project) => {
    set({ project, dirty: true, validation: null });
  },

  save: async () => {
    const { project, currentId } = get();
    if (!project) return;
    set({ loading: true, error: null });
    try {
      const id = currentId || project.artifactId || project.name;
      const saved = await saveProject(id, project);
      const projects = await listProjects();
      set({ project: saved, currentId: id, dirty: false, projects, loading: false });
    } catch (e) {
      set({ error: (e as Error).message, loading: false });
    }
  },

  remove: async (id) => {
    set({ loading: true, error: null });
    try {
      await deleteProject(id);
      const projects = await listProjects();
      const wasCurrent = get().currentId === id;
      set({
        projects,
        loading: false,
        ...(wasCurrent
          ? { currentId: null, project: null, dirty: false, validation: null }
          : {}),
      });
    } catch (e) {
      set({ error: (e as Error).message, loading: false });
    }
  },

  setValidation: (validation) => set({ validation }),
  setError: (error) => set({ error }),
  setDirty: (dirty) => set({ dirty }),
}));
