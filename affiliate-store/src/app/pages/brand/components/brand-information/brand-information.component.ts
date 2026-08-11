import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { Brand } from '../../models/brand.model';

@Component({
  selector: 'app-brand-information',
  templateUrl: './brand-information.component.html',
  styleUrl: './brand-information.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandInformationComponent {
  @Input({ required: true }) brand!: Brand;

  get websiteHost(): string | null {
    if (!this.brand.websiteUrl) {
      return null;
    }
    try {
      return new URL(this.brand.websiteUrl).host.replace(/^www\./, '');
    } catch {
      return this.brand.websiteUrl;
    }
  }
}
