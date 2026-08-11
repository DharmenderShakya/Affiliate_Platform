import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { FaqItem } from '../../../../shared/models/faq-item.model';

@Component({
  selector: 'app-comparison-faq',
  templateUrl: './comparison-faq.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ComparisonFaqComponent {
  @Input() faqs: FaqItem[] = [];
}
