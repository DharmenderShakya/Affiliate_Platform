import { BlogArticleStatus } from './blog-article.model';

export type BlogStatusFilter = BlogArticleStatus | 'all';
export type BlogFeaturedFilter = 'all' | 'featured' | 'not-featured';
export type BlogAiGeneratedFilter = 'all' | 'ai-generated' | 'manual';

/** Filter criteria sent as query params to GET /blog-articles (server-side, like Product). */
export interface BlogFilter {
  keyword: string;
  categoryId: string | 'all';
  tagId: string | 'all';
  status: BlogStatusFilter;
  featured: BlogFeaturedFilter;
  aiGenerated: BlogAiGeneratedFilter;
}

export const DEFAULT_BLOG_FILTER: BlogFilter = {
  keyword: '',
  categoryId: 'all',
  tagId: 'all',
  status: 'all',
  featured: 'all',
  aiGenerated: 'all',
};
