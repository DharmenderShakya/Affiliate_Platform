package com.affiliate.service.entity;

/** Optional admin-curated special-recognition badge for a compared product - distinct from the algorithmically-computed winner (see ComparisonServiceImpl#getWinnerRecommendation). */
public enum ComparisonProductBadge {
    BEST_OVERALL,
    BEST_VALUE,
    BEST_PERFORMANCE,
    BEST_BUDGET
}
