import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { BuyingGuide } from '../../models/buying-guide.model';
import { BuyingGuideService } from '../../services/buying-guide.service';

type ViewTab = 'overview' | 'sections' | 'products' | 'seo' | 'publishing';

@Component({
  selector: 'app-buying-guide-view',
  templateUrl: './buying-guide-view.component.html',
  styleUrls: ['./buying-guide-view.component.scss'],
  standalone: false,
})
export class BuyingGuideViewComponent implements OnInit {
  guide: BuyingGuide | null = null;
  loading = true;
  errorMessage: string | null = null;

  activeTab: ViewTab = 'overview';
  previewVisible = false;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly buyingGuideService: BuyingGuideService,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.buyingGuideService.getById(id).subscribe({
      next: (guide) => {
        this.guide = guide;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load buying guide.';
      },
    });
  }

  onSelectTab(tab: ViewTab): void {
    this.activeTab = tab;
  }

  onEdit(): void {
    if (this.guide) {
      this.router.navigate(['/buying-guides', this.guide.id, 'edit']);
    }
  }

  onBack(): void {
    this.router.navigate(['/buying-guides']);
  }

  onGuideUpdated(guide: BuyingGuide): void {
    this.guide = guide;
  }

  onOpenPreview(): void {
    this.previewVisible = true;
  }

  onClosePreview(): void {
    this.previewVisible = false;
  }
}
