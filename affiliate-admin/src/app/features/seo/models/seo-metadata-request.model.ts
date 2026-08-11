import { SeoEntityType } from './seo-metadata.model';

/** Payload for POST/PUT /seo - mirrors the backend's SeoMetadataRequest record. */
export interface SeoMetadataRequest {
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
