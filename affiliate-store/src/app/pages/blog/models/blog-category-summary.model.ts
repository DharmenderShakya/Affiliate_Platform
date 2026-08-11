/** Mirrors affiliate-api's BlogCategorySummary - a category used by at least one published article, with its count. */
export interface BlogCategorySummary {
  categoryId: string;
  categoryName: string;
  categorySlug: string;
  articleCount: number;
}
