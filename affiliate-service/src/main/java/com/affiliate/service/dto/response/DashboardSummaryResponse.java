package com.affiliate.service.dto.response;

import java.util.List;

public record DashboardSummaryResponse(
        long totalUsers,
        long activeUsers,
        long inactiveUsers,
        long verifiedUsers,
        List<RoleCountResponse> roleCounts,
        List<RecentUserResponse> recentUsers
) {
}
