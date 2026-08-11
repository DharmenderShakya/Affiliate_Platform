package com.affiliate.service.dto.response;

public record DashboardResponse(
        long totalProducts,
        long totalCategories,
        long totalBrands,
        long totalBlogs,
        long totalBuyingGuides,
        long totalDraftArticles,
        long totalPublishedArticles,
        long totalAiGeneratedArticles,
        long totalUsers,
        long totalRoles
) {
}
