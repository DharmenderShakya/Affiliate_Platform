import { AiContentType, AiProviderType } from './prompt-template.model';

/** Payload for POST /prompt-templates - creates the template and its initial version (version 1). */
export interface PromptTemplateRequest {
  name: string;
  contentType: AiContentType;
  providerType?: AiProviderType | null;
  description?: string;
  promptText: string;
  active?: boolean;
  defaultTemplate?: boolean;
}

/** Payload for PUT /prompt-templates/{id} - metadata only, never touches prompt text. */
export interface PromptTemplateUpdateRequest {
  name: string;
  contentType: AiContentType;
  providerType?: AiProviderType | null;
  description?: string;
  active?: boolean;
  defaultTemplate?: boolean;
}

/** Payload for POST /prompt-templates/{id}/versions - appends a version and bumps currentVersionNumber. */
export interface PromptTemplateVersionRequest {
  promptText: string;
  changeNotes?: string;
}
