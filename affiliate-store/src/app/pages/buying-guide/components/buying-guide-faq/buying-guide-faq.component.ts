import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { FaqItem } from '../../../../shared/models/faq-item.model';

@Component({
  selector: 'app-buying-guide-faq',
  templateUrl: './buying-guide-faq.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BuyingGuideFaqComponent {
  @Input() faqs: FaqItem[] = [];
}
