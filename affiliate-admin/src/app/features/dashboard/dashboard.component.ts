import { Component, OnInit } from '@angular/core';
import { Observable } from 'rxjs';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { DashboardService } from '../../core/services/dashboard.service';
import { DashboardSummary } from '../../core/models/dashboard-summary.model';
import { DashboardStats } from '../../core/models/dashboard-stats.model';
import { UserSummary } from '../../core/models/user-summary.model';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
  standalone: false
})
export class DashboardComponent implements OnInit {

  stats: DashboardStats | null = null;
  summary: DashboardSummary | null = null;
  loading = true;
  errorMessage: string | null = null;

  readonly currentUser$: Observable<UserSummary | null>;

  constructor(
    private readonly authService: AuthService,
    private readonly dashboardService: DashboardService,
    private readonly router: Router
  ) {
    this.currentUser$ = this.authService.currentUser$;
  }

  ngOnInit(): void {
    if (!this.authService.currentUser) {
      this.authService.loadCurrentUser().subscribe({ error: () => undefined });
    }

    // Business overview is ADMIN/SUPER_ADMIN only; other roles get a 403,
    // which we treat as "no overview to show" rather than a page error.
    this.dashboardService.getStats().subscribe({
      next: (stats) => (this.stats = stats),
      error: () => undefined
    });

    this.dashboardService.getSummary().subscribe({
      next: (summary) => {
        this.summary = summary;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load dashboard data.';
      }
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigateByUrl('/login');
  }
}
