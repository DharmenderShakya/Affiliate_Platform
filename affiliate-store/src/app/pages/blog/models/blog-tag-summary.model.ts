/** Mirrors affiliate-api's BlogTagSummary - a tag used by at least one published article, with its count. */
export interface BlogTagSummary {
  tagId: string;
  tagName: string;
  tagSlug: string;
  articleCount: number;
}
