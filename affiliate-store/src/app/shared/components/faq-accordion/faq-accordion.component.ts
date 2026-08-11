import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { FaqItem } from '../../models/faq-item.model';

@Component({
  selector: 'app-faq-accordion',
  templateUrl: './faq-accordion.component.html',
  styleUrl: './faq-accordion.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FaqAccordionComponent {
  @Input() faqs: FaqItem[] = [];
  @Input() accordionId = 'faqAccordion';

  trackById(_index: number, faq: FaqItem): string {
    return faq.id;
  }
}
