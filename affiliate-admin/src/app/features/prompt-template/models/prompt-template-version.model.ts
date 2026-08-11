/** Domain model for one version of a prompt template - shape of the backend's PromptTemplateVersionResponse. */
export interface PromptTemplateVersion {
  id: string;
  promptTemplateId: string;
  versionNumber: number;
  promptText: string;
  changeNotes: string | null;
  createdById: string | null;
  createdByName: string | null;
  createdAt: string;
}
