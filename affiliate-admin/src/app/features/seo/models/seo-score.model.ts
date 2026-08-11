/** One weighted rule evaluated by GET /seo/{id}/score (e.g. "meta title length", "has canonical URL"). */
export interface SeoCheckItem {
  rule: string;
  passed: boolean;
  weight: number;
  message: string;
}

/** Weighted 0-100 SEO score with an A-F grade, computed server-side - not persisted, recalculated on demand. */
export interface SeoScore {
  metadataId: string;
  score: number;
  grade: string;
  checks: SeoCheckItem[];
}
