import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Input, OnDestroy, OnInit } from '@angular/core';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { Product } from '../../models/product.model';
import { WishlistService } from '../../../user-features/services/wishlist.service';

/**
 * Wishlist toggle, reused across every product card and Product Details.
 * Lives in SharedModule (not user-features) so every feature module that
 * already imports SharedModule gets it for free — WishlistService itself
 * is providedIn: 'root', so injecting it here doesn't require an NgModule
 * import of user-features (which would risk a circular module graph, since
 * user-features' own pages need SharedModule too).
 */
@Component({
  selector: 'app-wishlist-button',
  templateUrl: './wishlist-button.component.html',
  styleUrl: './wishlist-button.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WishlistButtonComponent implements OnInit, OnDestroy {
  @Input({ required: true }) product!: Product;
  /** 'icon' for card overlays; 'labeled' for the full-width Product Details button. */
  @Input() variant: 'icon' | 'labeled' = 'icon';

  inWishlist = false;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly wishlistService: WishlistService,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  ngOnInit(): void {
    this.wishlistService.ids$.pipe(takeUntil(this.destroy$)).subscribe((ids) => {
      this.inWishlist = ids.has(this.product.id);
      this.cdr.markForCheck();
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  toggle(): void {
    this.wishlistService.toggle(this.product);
  }

  get ariaLabel(): string {
    return `${this.inWishlist ? 'Remove' : 'Add'} ${this.product.name} ${this.inWishlist ? 'from' : 'to'} wishlist`;
  }
}
