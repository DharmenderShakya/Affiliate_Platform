export type AiProviderType = 'OPENAI' | 'ANTHROPIC' | 'GOOGLE' | 'AZURE_OPENAI' | 'CUSTOM';

/**
 * Domain model for one configured AI provider - shape of the backend's AiProviderResponse.
 * There is no create/update/delete endpoint for providers - they're only listed and health-checked
 * here; apiKey is never returned raw, only as maskedApiKey.
 */
export interface AiProvider {
  id: string;
  name: string;
  provider: AiProviderType;
  model: string;
  maskedApiKey: string;
  maxTokens: number;
  temperature: number;
  defaultProvider: boolean;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

/** Result of a live completion call through a provider, to verify connectivity/credentials - not cached. */
export interface AiProviderHealthCheck {
  providerId: string;
  providerName: string;
  providerType: AiProviderType;
  healthy: boolean;
  responseTimeMs: number;
  errorMessage: string | null;
  checkedAt: string;
}
