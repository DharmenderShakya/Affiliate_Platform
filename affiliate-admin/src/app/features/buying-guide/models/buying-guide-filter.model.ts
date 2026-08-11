import { BuyingGuideStatus } from './buying-guide.model';

export type BuyingGuideStatusFilter = BuyingGuideStatus | 'all';
export type BuyingGuideFeaturedFilter = 'all' | 'featured' | 'not-featured';
export type BuyingGuideAiGeneratedFilter = 'all' | 'ai-generated' | 'manual';

/** Filter criteria sent as query params to GET /buying-guides (server-side, like Product/Blog). */
export interface BuyingGuideFilter {
  keyword: string;
  categoryId: string | 'all';
  tagId: string | 'all';
  status: BuyingGuideStatusFilter;
  featured: BuyingGuideFeaturedFilter;
  aiGenerated: BuyingGuideAiGeneratedFilter;
}

export const DEFAULT_BUYING_GUIDE_FILTER: BuyingGuideFilter = {
  keyword: '',
  categoryId: 'all',
  tagId: 'all',
  status: 'all',
  featured: 'all',
  aiGenerated: 'all',
};
