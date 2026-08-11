import { ComparisonStatus } from './comparison.model';

export type ComparisonStatusFilter = ComparisonStatus | 'all';
export type ComparisonFeaturedFilter = 'all' | 'featured' | 'not-featured';
export type ComparisonAiGeneratedFilter = 'all' | 'ai-generated' | 'manual';

/** Filter criteria sent as query params to GET /comparisons (server-side, like Product/Blog/Buying Guide). */
export interface ComparisonFilter {
  keyword: string;
  categoryId: string | 'all';
  tagId: string | 'all';
  status: ComparisonStatusFilter;
  featured: ComparisonFeaturedFilter;
  aiGenerated: ComparisonAiGeneratedFilter;
}

export const DEFAULT_COMPARISON_FILTER: ComparisonFilter = {
  keyword: '',
  categoryId: 'all',
  tagId: 'all',
  status: 'all',
  featured: 'all',
  aiGenerated: 'all',
};
