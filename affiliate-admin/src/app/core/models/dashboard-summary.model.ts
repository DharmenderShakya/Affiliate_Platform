export interface RoleCount {
  role: string;
  count: number;
}

export interface RecentUser {
  id: string;
  fullName: string;
  email: string;
  roles: string[];
  createdAt: string;
}

export interface DashboardSummary {
  totalUsers: number;
  activeUsers: number;
  inactiveUsers: number;
  verifiedUsers: number;
  roleCounts: RoleCount[];
  recentUsers: RecentUser[];
}
