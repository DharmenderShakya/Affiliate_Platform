import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Input, OnDestroy, OnInit } from '@angular/core';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { Product } from '../../models/product.model';
import { CompareService, MAX_COMPARE_PRODUCTS } from '../../../user-features/services/compare.service';

const LIMIT_MESSAGE_DURATION_MS = 3000;

/** Compare toggle, reused across every product card and Product Details. See WishlistButtonComponent for why this lives in SharedModule. */
@Component({
  selector: 'app-compare-button',
  templateUrl: './compare-button.component.html',
  styleUrl: './compare-button.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CompareButtonComponent implements OnInit, OnDestroy {
  @Input({ required: true }) product!: Product;
  /** 'icon' for card overlays; 'labeled' for the full-width Product Details button. */
  @Input() variant: 'icon' | 'labeled' = 'icon';

  inCompare = false;
  limitMessageVisible = false;
  readonly maxCompare = MAX_COMPARE_PRODUCTS;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly compareService: CompareService,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  ngOnInit(): void {
    this.compareService.ids$.pipe(takeUntil(this.destroy$)).subscribe((ids) => {
      this.inCompare = ids.has(this.product.id);
      this.cdr.markForCheck();
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  toggle(): void {
    const result = this.compareService.toggle(this.product);
    if (result === 'limit_reached') {
      this.limitMessageVisible = true;
      this.cdr.markForCheck();
      setTimeout(() => {
        this.limitMessageVisible = false;
        this.cdr.markForCheck();
      }, LIMIT_MESSAGE_DURATION_MS);
    }
  }

  get ariaLabel(): string {
    return `${this.inCompare ? 'Remove' : 'Add'} ${this.product.name} ${this.inCompare ? 'from' : 'to'} compare`;
  }
}
