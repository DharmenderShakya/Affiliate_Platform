/** Mirrors affiliate-api's BuyingGuideProductBadge enum. */
export type BuyingGuideProductBadge =
  | 'EDITORS_CHOICE'
  | 'BEST_OVERALL'
  | 'BEST_BUDGET'
  | 'BEST_PREMIUM'
  | 'BEST_FOR_BEGINNERS'
  | 'BEST_FOR_PROFESSIONALS'
  | 'BEST_VALUE';

export const BUYING_GUIDE_BADGE_LABELS: Record<BuyingGuideProductBadge, string> = {
  EDITORS_CHOICE: "Editor's Choice",
  BEST_OVERALL: 'Best Overall',
  BEST_BUDGET: 'Best Budget',
  BEST_PREMIUM: 'Best Premium',
  BEST_FOR_BEGINNERS: 'Best for Beginners',
  BEST_FOR_PROFESSIONALS: 'Best for Professionals',
  BEST_VALUE: 'Best Value',
};
