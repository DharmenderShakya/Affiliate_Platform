/**
 * Content types with a real /ai/generate-* endpoint. FAQ and PROS_CONS are only generated
 * in-context from ComparisonController (generate-faq/generate-pros-cons); CATEGORY_DESCRIPTION
 * and BRAND_DESCRIPTION have no generate endpoint at all yet.
 */
export type GenerateableContentType =
  | 'BLOG_ARTICLE'
  | 'PRODUCT_REVIEW'
  | 'PRODUCT_DESCRIPTION'
  | 'BUYING_GUIDE'
  | 'COMPARISON'
  | 'SEO_META';

/** Payload for every POST /ai/generate-* endpoint - mirrors the backend's AiPromptRequest record. */
export interface AiPromptRequest {
  referenceId?: string;
  prompt: string;
  aiProviderId?: string;
}

export const GENERATEABLE_CONTENT_TYPES: { value: GenerateableContentType; label: string }[] = [
  { value: 'BLOG_ARTICLE', label: 'Blog Article' },
  { value: 'PRODUCT_REVIEW', label: 'Product Review' },
  { value: 'PRODUCT_DESCRIPTION', label: 'Product Description' },
  { value: 'BUYING_GUIDE', label: 'Buying Guide' },
  { value: 'COMPARISON', label: 'Comparison' },
  { value: 'SEO_META', label: 'SEO Metadata' },
];
