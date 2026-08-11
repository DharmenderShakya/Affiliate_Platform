export type SeoAiGenerationStatus = 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';

/**
 * Result of POST /seo/entity/{type}/{id}/generate-ai - shape of the backend's
 * AiGenerationRequestResponse. Nothing is persisted onto the SEO metadata record automatically;
 * `generatedContent` is a raw "Title: .../Description: ..." suggestion for manual review, which
 * the SEO metadata form parses client-side into suggestedTitle/suggestedDescription so the admin
 * can review and apply it with one click.
 */
export interface SeoAiGeneration {
  id: string;
  status: SeoAiGenerationStatus;
  generatedContent: string | null;
  errorMessage: string | null;
}
