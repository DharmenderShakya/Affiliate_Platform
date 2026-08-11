import { SeoManagedEntityType } from './seo-metadata.model';

/** Lightweight summary of one entity of a given type, for the entity picker and editor header. */
export interface SeoEntityOption {
  id: string;
  title: string;
  subtitle: string;
}

export interface SeoEntityOptionPage {
  content: SeoEntityOption[];
  totalElements: number;
  totalPages: number;
}

/** Admin route each managed entity type's own module is mounted at, for "view source record" links. */
export const SEO_ENTITY_ADMIN_ROUTE: Record<SeoManagedEntityType, string> = {
  PRODUCT: '/products',
  CATEGORY: '/categories',
  BRAND: '/brands',
  BLOG_ARTICLE: '/blog',
  BUYING_GUIDE: '/buying-guides',
  COMPARISON: '/comparisons',
};
