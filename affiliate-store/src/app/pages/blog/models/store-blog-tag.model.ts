import { PagedResponse } from '../../../shared/models/paged-response.model';
import { BlogTagSummary } from './blog-tag-summary.model';
import { StoreBlogSummary } from './store-blog-summary.model';

/** Mirrors affiliate-api's StoreBlogTagResponse - payload for GET /store/blogs/tag/{slug}. */
export interface StoreBlogTag {
  id: string;
  name: string;
  slug: string;
  description: string | null;
  blogCount: number;
  blogs: PagedResponse<StoreBlogSummary>;
  relatedTags: BlogTagSummary[];
}
