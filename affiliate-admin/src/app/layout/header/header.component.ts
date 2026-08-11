import { Component } from '@angular/core';
import { environment } from '../../../environments/environment';
import { DashboardStats } from '../../core/models/dashboard-stats.model';
import { DashboardSummary } from '../../core/models/dashboard-summary.model';
import { Observable } from 'rxjs';
import { UserSummary } from '../../core/models/user-summary.model';
import { AuthService } from '../../core/services/auth.service';
import { DashboardService } from '../../core/services/dashboard.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrl: './header.component.scss',
  standalone: false,
})
export class HeaderComponent {
  readonly siteName = '';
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
