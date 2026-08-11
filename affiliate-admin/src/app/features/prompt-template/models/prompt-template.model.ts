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

export type AiProviderType = 'OPENAI' | 'ANTHROPIC' | 'GOOGLE' | 'AZURE_OPENAI' | 'CUSTOM';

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

export const AI_PROVIDER_TYPE_OPTIONS: AiProviderType[] = ['OPENAI', 'ANTHROPIC', 'GOOGLE', 'AZURE_OPENAI', 'CUSTOM'];

/**
 * Domain model for a reusable, versioned AI prompt template - shape of the backend's
 * PromptTemplateResponse. The prompt text itself lives on its versions, not here - see
 * PromptTemplateVersion; this only tracks currentVersionNumber.
 */
export interface PromptTemplate {
  id: string;
  name: string;
  contentType: AiContentType;
  providerType: AiProviderType | null;
  description: string | null;
  currentVersionNumber: number;
  active: boolean;
  defaultTemplate: boolean;
  createdAt: string;
  updatedAt: string;
}
