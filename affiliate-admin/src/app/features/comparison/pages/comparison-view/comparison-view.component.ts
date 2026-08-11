import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Comparison } from '../../models/comparison.model';
import { ComparisonService } from '../../services/comparison.service';

type ViewTab = 'overview' | 'products' | 'table' | 'scores' | 'winner' | 'seo' | 'publishing';

@Component({
  selector: 'app-comparison-view',
  templateUrl: './comparison-view.component.html',
  styleUrls: ['./comparison-view.component.scss'],
  standalone: false,
})
export class ComparisonViewComponent implements OnInit {
  comparison: Comparison | null = null;
  loading = true;
  errorMessage: string | null = null;

  activeTab: ViewTab = 'overview';
  previewVisible = false;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly comparisonService: ComparisonService,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.comparisonService.getById(id).subscribe({
      next: (comparison) => {
        this.comparison = comparison;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load comparison.';
      },
    });
  }

  onSelectTab(tab: ViewTab): void {
    this.activeTab = tab;
  }

  onEdit(): void {
    if (this.comparison) {
      this.router.navigate(['/comparisons', this.comparison.id, 'edit']);
    }
  }

  onBack(): void {
    this.router.navigate(['/comparisons']);
  }

  onComparisonUpdated(comparison: Comparison): void {
    this.comparison = comparison;
  }

  onOpenPreview(): void {
    this.previewVisible = true;
  }

  onClosePreview(): void {
    this.previewVisible = false;
  }
}
