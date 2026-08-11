/** Mirrors affiliate-api's ComparisonSectionResponse - one admin-authored, titled content block (e.g. "Introduction", "Quick Verdict", "Key Differences"). */
export interface ComparisonSection {
  id: string;
  comparisonId: string;
  title: string;
  content: string;
  displayOrder: number;
}
