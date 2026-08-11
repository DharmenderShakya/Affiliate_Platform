/** Filter/sort/page state for the blog listing - kept in the URL's query params so the page is bookmarkable/shareable. */
export interface BlogSearchFilter {
  search?: string;
  category?: string;
  tag?: string;
  sort?: string;
  page: number;
  size: number;
}

export const BLOG_PAGE_SIZE = 12;

export function createDefaultBlogFilter(): BlogSearchFilter {
  return { page: 0, size: BLOG_PAGE_SIZE };
}
