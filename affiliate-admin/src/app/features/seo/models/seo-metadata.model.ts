export type SeoEntityType =
  | 'PRODUCT'
  | 'CATEGORY'
  | 'BRAND'
  | 'BLOG_ARTICLE'
  | 'BUYING_GUIDE'
  | 'COMPARISON'
  | 'CUSTOM_PAGE';

/** Every entity type except CUSTOM_PAGE has a real backing record that can be browsed/searched. */
export type SeoManagedEntityType = Exclude<SeoEntityType, 'CUSTOM_PAGE'>;

export const SEO_ENTITY_TYPE_LABELS: Record<SeoEntityType, string> = {
  PRODUCT: 'Product',
  CATEGORY: 'Category',
  BRAND: 'Brand',
  BLOG_ARTICLE: 'Blog Article',
  BUYING_GUIDE: 'Buying Guide',
  COMPARISON: 'Comparison',
  CUSTOM_PAGE: 'Custom Page',
};

/** Domain model for one SEO metadata record - shape of the backend's SeoMetadataResponse. */
export interface SeoMetadata {
  id: string;
  entityType: SeoEntityType;
  entityId: string | null;
  urlPath: string | null;
  metaTitle: string | null;
  metaDescription: string | null;
  metaKeywords: string | null;
  canonicalUrl: string | null;
  robotsIndex: boolean;
  robotsFollow: boolean;
  ogTitle: string | null;
  ogDescription: string | null;
  ogImageUrl: string | null;
  twitterTitle: string | null;
  twitterDescription: string | null;
  twitterImageUrl: string | null;
  createdAt: string;
  updatedAt: string;
}
