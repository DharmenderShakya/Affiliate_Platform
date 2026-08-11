import { Component, Input } from '@angular/core';
import { SeoScore } from '../../models/seo-score.model';

@Component({
  selector: 'app-seo-score-panel',
  templateUrl: './seo-score-panel.component.html',
  styleUrls: ['./seo-score-panel.component.scss'],
  standalone: false,
})
export class SeoScorePanelComponent {
  @Input() score: SeoScore | null = null;
  @Input() loading = false;

  get barClass(): string {
    const value = this.score?.score ?? 0;
    if (value >= 80) return 'bg-success';
    if (value >= 60) return 'bg-info';
    if (value >= 40) return 'bg-warning';
    return 'bg-danger';
  }
}
