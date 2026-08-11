package com.affiliate.service.service.impl;

import com.affiliate.service.dto.response.DashboardResponse;
import com.affiliate.service.dto.response.DashboardSummaryResponse;
import com.affiliate.service.dto.response.RecentUserResponse;
import com.affiliate.service.dto.response.RoleCountResponse;
import com.affiliate.service.mapper.RecentUserMapper;
import com.affiliate.service.repository.RoleRepository;
import com.affiliate.service.repository.UserRepository;
import com.affiliate.service.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RecentUserMapper recentUserMapper;

    @Override
    public DashboardResponse getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalRoles = roleRepository.count();

        // Products/Categories/Brands/Blogs/Buying Guides/Articles are placeholder
        // counts until those CMS modules are implemented; swap in real repository
        // counts as each module ships.
        return new DashboardResponse(
                128L,
                18L,
                42L,
                56L,
                12L,
                9L,
                47L,
                23L,
                totalUsers,
                totalRoles
        );
    }

    @Override
    public DashboardSummaryResponse getSummary() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByActiveTrue();
        long verifiedUsers = userRepository.countByEmailVerifiedTrue();

        List<RoleCountResponse> roleCounts = userRepository.countUsersByRole().stream()
                .map(projection -> new RoleCountResponse(projection.getRoleName(), projection.getUserCount()))
                .toList();

        List<RecentUserResponse> recentUsers = userRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(recentUserMapper::toRecentUser)
                .toList();

        return new DashboardSummaryResponse(
                totalUsers,
                activeUsers,
                totalUsers - activeUsers,
                verifiedUsers,
                roleCounts,
                recentUsers
        );
    }
}
