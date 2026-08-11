export type SeoEntityType =
  | 'PRODUCT'
  | 'CATEGORY'
  | 'BRAND'
  | 'BLOG_ARTICLE'
  | 'BUYING_GUIDE'
  | 'COMPARISON'
  | 'CUSTOM_PAGE';

/**
 * Domain model for a guide's SEO metadata record - shape of the backend's
 * SeoMetadataResponse. SEO metadata is a generic entity keyed by
 * (entityType, entityId); this module only ever reads/writes records where
 * entityType is 'BUYING_GUIDE'.
 */
export interface BuyingGuideSeoMetadata {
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

/** Payload for POST/PUT /seo - mirrors the backend's SeoMetadataRequest record. */
export interface BuyingGuideSeoMetadataRequest {
  entityType: SeoEntityType;
  entityId?: string | null;
  urlPath?: string;
  metaTitle?: string;
  metaDescription?: string;
  metaKeywords?: string;
  canonicalUrl?: string;
  robotsIndex?: boolean;
  robotsFollow?: boolean;
  ogTitle?: string;
  ogDescription?: string;
  ogImageUrl?: string;
  twitterTitle?: string;
  twitterDescription?: string;
  twitterImageUrl?: string;
}

/**
 * Deterministic Schema.org Article JSON-LD for a guide (GET /buying-guides/{id}/schema).
 * Built from the guide's own fields on the backend - not AI-generated, not persisted.
 */
export interface BuyingGuideSchemaOrgArticle {
  '@context': string;
  '@type': string;
  headline: string;
  description: string;
  image: string;
  author: {
    '@type': string;
    name: string;
  };
  datePublished: string;
  dateModified: string;
}
