/** Payload for POST /prompt-templates/{id}/preview - a dry run, no AI provider is called. */
export interface PromptPreviewRequest {
  variables: Record<string, string>;
}

export interface PromptPreviewResponse {
  renderedPrompt: string;
  versionNumber: number;
}
