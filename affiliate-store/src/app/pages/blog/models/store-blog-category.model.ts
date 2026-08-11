import { PagedResponse } from '../../../shared/models/paged-response.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { StoreBlogSummary } from './store-blog-summary.model';

/** Mirrors affiliate-api's StoreBlogCategoryResponse - payload for GET /store/blogs/category/{slug}. */
export interface StoreBlogCategory {
  id: string;
  name: string;
  slug: string;
  description: string | null;
  imageUrl: string | null;
  blogCount: number;
  blogs: PagedResponse<StoreBlogSummary>;
  relatedCategories: StoreCategorySummary[];
}
