import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { SeoManagedEntityType } from '../../models/seo-metadata.model';
import { SeoEntityOption } from '../../models/seo-entity-option.model';

@Component({
  selector: 'app-seo-dashboard',
  templateUrl: './seo-dashboard.component.html',
  styleUrls: ['./seo-dashboard.component.scss'],
  standalone: false,
})
export class SeoDashboardComponent {
  selectedType: SeoManagedEntityType = 'PRODUCT';
  lookupId = '';

  constructor(private readonly router: Router) {}

  onTypeChange(type: SeoManagedEntityType): void {
    this.selectedType = type;
  }

  onEntityOpened(option: SeoEntityOption): void {
    this.router.navigate(['/seo', this.selectedType, option.id]);
  }

  onNewCustomPage(): void {
    this.router.navigate(['/seo/custom-page/new']);
  }

  onOpenTools(): void {
    this.router.navigate(['/seo/tools']);
  }

  onLookup(): void {
    const id = this.lookupId.trim();
    if (id) {
      this.router.navigate(['/seo/record', id]);
    }
  }
}
