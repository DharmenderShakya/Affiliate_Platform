import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';

/** Sticky-on-desktop layout wrapper around the purchase box + share buttons. */
@Component({
  selector: 'app-sticky-affiliate-sidebar',
  templateUrl: './sticky-affiliate-sidebar.component.html',
  styleUrl: './sticky-affiliate-sidebar.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class StickyAffiliateSidebarComponent {
  @Input({ required: true }) product!: Product;
  @Input({ required: true }) shareUrl!: string;
}
