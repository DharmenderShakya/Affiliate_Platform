/** Mirrors affiliate-api's ComparisonProductBadge enum - admin-curated, distinct from the algorithmically-computed winner. */
export type ComparisonProductBadge = 'BEST_OVERALL' | 'BEST_VALUE' | 'BEST_PERFORMANCE' | 'BEST_BUDGET';

export const COMPARISON_BADGE_LABELS: Record<ComparisonProductBadge, string> = {
  BEST_OVERALL: 'Best Overall',
  BEST_VALUE: 'Best Value',
  BEST_PERFORMANCE: 'Best Performance',
  BEST_BUDGET: 'Best Budget Option',
};
