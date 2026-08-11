import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ProsConsItem } from '../../../../shared/models/pros-cons-item.model';
import { BuyingGuideProductView } from '../../models/buying-guide-product-view.model';

@Component({
  selector: 'app-buying-guide-comparison',
  templateUrl: './buying-guide-comparison.component.html',
  styleUrl: './buying-guide-comparison.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BuyingGuideComparisonComponent {
  @Input() products: BuyingGuideProductView[] = [];

  trackById(_index: number, view: BuyingGuideProductView): string {
    return view.id;
  }

  pros(view: BuyingGuideProductView): ProsConsItem[] {
    return view.prosAndCons.filter((item) => item.type === 'PRO');
  }

  cons(view: BuyingGuideProductView): ProsConsItem[] {
    return view.prosAndCons.filter((item) => item.type === 'CON');
  }
}
