import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { BuyingGuideSection } from '../../models/buying-guide-section.model';

/**
 * Generic titled-content-section renderer. affiliate-api stores every
 * admin-authored block (Introduction, Quick Summary, Buying Factors, How We
 * Selected, How We Tested, etc.) as the same flat BuyingGuideSection shape -
 * one component rendering that shape, looped over guide.sections, is what
 * lets any future section title appear with zero new Angular code.
 */
@Component({
  selector: 'app-buying-guide-factors',
  templateUrl: './buying-guide-factors.component.html',
  styleUrl: './buying-guide-factors.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BuyingGuideFactorsComponent {
  @Input({ required: true }) section!: BuyingGuideSection;
}
