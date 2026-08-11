package com.affiliate.service.service.impl;

import com.affiliate.service.dto.response.DashboardResponse;
import com.affiliate.service.dto.response.DashboardSummaryResponse;
import com.affiliate.service.entity.Role;
import com.affiliate.service.entity.User;
import com.affiliate.service.mapper.RecentUserMapper;
import com.affiliate.service.repository.RoleRepository;
import com.affiliate.service.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Spy
    private RecentUserMapper recentUserMapper = new RecentUserMapper();

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    @Test
    void getSummary_aggregatesUserCountsAndRecentUsers() {
        when(userRepository.count()).thenReturn(10L);
        when(userRepository.countByActiveTrue()).thenReturn(7L);
        when(userRepository.countByEmailVerifiedTrue()).thenReturn(4L);

        UserRepository.RoleUserCount adminCount = mock(UserRepository.RoleUserCount.class);
        when(adminCount.getRoleName()).thenReturn("ADMIN");
        when(adminCount.getUserCount()).thenReturn(2L);

        UserRepository.RoleUserCount userCount = mock(UserRepository.RoleUserCount.class);
        when(userCount.getRoleName()).thenReturn("USER");
        when(userCount.getUserCount()).thenReturn(8L);

        when(userRepository.countUsersByRole()).thenReturn(List.of(adminCount, userCount));

        Role role = Role.builder().name("USER").build();
        User recentUser = User.builder()
                .email("new.user@example.com")
                .firstName("New")
                .lastName("User")
                .roles(Set.of(role))
                .build();
        recentUser.setId(UUID.randomUUID());
        recentUser.setCreatedAt(Instant.now());

        when(userRepository.findTop5ByOrderByCreatedAtDesc()).thenReturn(List.of(recentUser));

        DashboardSummaryResponse summary = dashboardService.getSummary();

        assertThat(summary.totalUsers()).isEqualTo(10L);
        assertThat(summary.activeUsers()).isEqualTo(7L);
        assertThat(summary.inactiveUsers()).isEqualTo(3L);
        assertThat(summary.verifiedUsers()).isEqualTo(4L);
        assertThat(summary.roleCounts()).hasSize(2);
        assertThat(summary.recentUsers()).hasSize(1);
        assertThat(summary.recentUsers().get(0).fullName()).isEqualTo("New User");
        assertThat(summary.recentUsers().get(0).roles()).containsExactly("USER");
    }

    @Test
    void getDashboardStats_returnsUserAndRoleCountsAlongsidePlaceholderStats() {
        when(userRepository.count()).thenReturn(10L);
        when(roleRepository.count()).thenReturn(5L);

        DashboardResponse response = dashboardService.getDashboardStats();

        assertThat(response.totalUsers()).isEqualTo(10L);
        assertThat(response.totalRoles()).isEqualTo(5L);
        assertThat(response.totalProducts()).isGreaterThanOrEqualTo(0L);
        assertThat(response.totalCategories()).isGreaterThanOrEqualTo(0L);
        assertThat(response.totalBrands()).isGreaterThanOrEqualTo(0L);
        assertThat(response.totalBlogs()).isGreaterThanOrEqualTo(0L);
        assertThat(response.totalBuyingGuides()).isGreaterThanOrEqualTo(0L);
        assertThat(response.totalDraftArticles()).isGreaterThanOrEqualTo(0L);
        assertThat(response.totalPublishedArticles()).isGreaterThanOrEqualTo(0L);
        assertThat(response.totalAiGeneratedArticles()).isGreaterThanOrEqualTo(0L);
    }
}
