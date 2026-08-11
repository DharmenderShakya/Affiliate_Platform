export type AiContentType =
  | 'BLOG_ARTICLE'
  | 'PRODUCT_DESCRIPTION'
  | 'PRODUCT_REVIEW'
  | 'BUYING_GUIDE'
  | 'COMPARISON'
  | 'CATEGORY_DESCRIPTION'
  | 'BRAND_DESCRIPTION'
  | 'SEO_META'
  | 'FAQ'
  | 'PROS_CONS';

export type AiGenerationStatus = 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';

export const AI_CONTENT_TYPE_LABELS: Record<AiContentType, string> = {
  BLOG_ARTICLE: 'Blog Article',
  PRODUCT_DESCRIPTION: 'Product Description',
  PRODUCT_REVIEW: 'Product Review',
  BUYING_GUIDE: 'Buying Guide',
  COMPARISON: 'Comparison',
  CATEGORY_DESCRIPTION: 'Category Description',
  BRAND_DESCRIPTION: 'Brand Description',
  SEO_META: 'SEO Metadata',
  FAQ: 'FAQ',
  PROS_CONS: 'Pros & Cons',
};

/**
 * Domain model for one AI generation request - shape of the backend's AiGenerationRequestResponse.
 * A generation failure (upstream provider error) is recorded here as status FAILED with an
 * errorMessage, never thrown as an HTTP error - the generate-* endpoints always return 200.
 */
export interface AiGenerationRequest {
  id: string;
  aiProviderId: string | null;
  aiProviderName: string | null;
  contentType: AiContentType;
  referenceId: string | null;
  prompt: string;
  generatedContent: string | null;
  status: AiGenerationStatus;
  errorMessage: string | null;
  tokensUsed: number | null;
  retryCount: number;
  requestedById: string | null;
  requestedByName: string | null;
  createdAt: string;
  updatedAt: string;
}
