import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { FaqItem } from '../../../../shared/models/faq-item.model';

@Component({
  selector: 'app-brand-faq',
  templateUrl: './brand-faq.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandFaqComponent {
  @Input() faqs: FaqItem[] = [];
}
