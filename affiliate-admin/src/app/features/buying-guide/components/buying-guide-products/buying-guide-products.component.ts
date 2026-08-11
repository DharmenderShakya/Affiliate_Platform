import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap, takeUntil } from 'rxjs/operators';
import { BuyingGuide, BuyingGuideProduct } from '../../models/buying-guide.model';
import { BuyingGuideService } from '../../services/buying-guide.service';
import { Product } from '../../../product/models/product.model';
import { ProductService } from '../../../product/services/product.service';
import { DEFAULT_PRODUCT_FILTER } from '../../../product/models/product-filter.model';
import { DEFAULT_PRODUCT_SORT } from '../../../product/models/product-sort.model';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-buying-guide-products',
  templateUrl: './buying-guide-products.component.html',
  styleUrls: ['./buying-guide-products.component.scss'],
  standalone: false,
})
export class BuyingGuideProductsComponent implements OnInit, OnDestroy {
  @Input({ required: true }) guideId!: string;
  @Input() products: BuyingGuideProduct[] = [];
  @Output() readonly updated = new EventEmitter<BuyingGuide>();

  addFormVisible = false;
  searchTerm = '';
  searchResults: Product[] = [];
  searching = false;
  selectedProduct: Product | null = null;

  readonly addForm: FormGroup;
  editingItemId: string | null = null;
  readonly editForm: FormGroup;

  busy = false;
  affiliateLinkLoadingId: string | null = null;

  private readonly search$ = new Subject<string>();
  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly fb: FormBuilder,
    private readonly buyingGuideService: BuyingGuideService,
    private readonly productService: ProductService,
    private readonly toast: ToastService,
  ) {
    this.addForm = this.fb.nonNullable.group({
      displayOrder: [0, [Validators.required, Validators.min(0)]],
      recommendationLabel: [''],
      note: [''],
    });
    this.editForm = this.fb.nonNullable.group({
      displayOrder: [0, [Validators.required, Validators.min(0)]],
      recommendationLabel: [''],
      note: [''],
    });
  }

  ngOnInit(): void {
    this.search$
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        switchMap((keyword) => {
          this.searching = true;
          return this.productService.search(
            { ...DEFAULT_PRODUCT_FILTER, keyword },
            0,
            10,
            DEFAULT_PRODUCT_SORT,
          );
        }),
        takeUntil(this.destroy$),
      )
      .subscribe({
        next: (result) => {
          this.searching = false;
          this.searchResults = result.content;
        },
        error: () => (this.searching = false),
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onOpenAddForm(): void {
    this.addFormVisible = true;
    this.selectedProduct = null;
    this.searchTerm = '';
    this.searchResults = [];
    this.addForm.reset({ displayOrder: this.products.length, recommendationLabel: '', note: '' });
  }

  onCancelAdd(): void {
    this.addFormVisible = false;
  }

  onSearchTermChange(term: string): void {
    this.searchTerm = term;
    this.search$.next(term);
  }

  onSelectProduct(product: Product): void {
    this.selectedProduct = product;
    this.searchResults = [];
    this.searchTerm = product.name;
  }

  onConfirmAdd(): void {
    if (!this.selectedProduct || this.addForm.invalid) {
      this.addForm.markAllAsTouched();
      return;
    }

    const value = this.addForm.getRawValue();
    this.busy = true;

    this.buyingGuideService
      .addProduct(this.guideId, {
        productId: this.selectedProduct.id,
        displayOrder: value.displayOrder,
        recommendationLabel: value.recommendationLabel.trim() || undefined,
        note: value.note.trim() || undefined,
      })
      .subscribe({
        next: (guide) => {
          this.busy = false;
          this.addFormVisible = false;
          this.updated.emit(guide);
          this.toast.success(`"${this.selectedProduct?.name}" added to recommended products.`);
        },
        error: (error) => {
          this.busy = false;
          this.toast.error(error?.error?.message ?? 'Unable to add product.');
        },
      });
  }

  onEdit(item: BuyingGuideProduct): void {
    this.editingItemId = item.id;
    this.editForm.reset({
      displayOrder: item.displayOrder,
      recommendationLabel: item.recommendationLabel ?? '',
      note: item.note ?? '',
    });
  }

  onCancelEdit(): void {
    this.editingItemId = null;
  }

  onSaveEdit(item: BuyingGuideProduct): void {
    if (this.editForm.invalid) {
      this.editForm.markAllAsTouched();
      return;
    }

    const value = this.editForm.getRawValue();
    this.busy = true;

    this.buyingGuideService
      .updateProduct(this.guideId, item.id, {
        productId: item.productId,
        displayOrder: value.displayOrder,
        recommendationLabel: value.recommendationLabel.trim() || undefined,
        note: value.note.trim() || undefined,
      })
      .subscribe({
        next: (guide) => {
          this.busy = false;
          this.editingItemId = null;
          this.updated.emit(guide);
          this.toast.success('Recommendation updated.');
        },
        error: (error) => {
          this.busy = false;
          this.toast.error(error?.error?.message ?? 'Unable to update recommendation.');
        },
      });
  }

  onRemove(item: BuyingGuideProduct): void {
    this.busy = true;
    this.buyingGuideService.removeProduct(this.guideId, item.id).subscribe({
      next: (guide) => {
        this.busy = false;
        this.updated.emit(guide);
        this.toast.success(`"${item.productName}" removed from recommended products.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to remove product.');
      },
    });
  }

  /** BuyingGuideProductResponse doesn't carry the affiliate link, so it's fetched from the product record on demand. */
  onOpenAffiliateLink(item: BuyingGuideProduct): void {
    this.affiliateLinkLoadingId = item.id;
    this.productService.getById(item.productId).subscribe({
      next: (product) => {
        this.affiliateLinkLoadingId = null;
        window.open(product.affiliateUrl, '_blank', 'noopener');
      },
      error: (error) => {
        this.affiliateLinkLoadingId = null;
        this.toast.error(error?.error?.message ?? 'Unable to load affiliate link.');
      },
    });
  }

  onMove(item: BuyingGuideProduct, direction: -1 | 1): void {
    const sorted = [...this.products].sort((a, b) => a.displayOrder - b.displayOrder);
    const index = sorted.findIndex((p) => p.id === item.id);
    const targetIndex = index + direction;
    if (targetIndex < 0 || targetIndex >= sorted.length) {
      return;
    }

    [sorted[index], sorted[targetIndex]] = [sorted[targetIndex], sorted[index]];
    const orderedItemIds = sorted.map((p) => p.id);

    this.busy = true;
    this.buyingGuideService.reorderProducts(this.guideId, { orderedItemIds }).subscribe({
      next: (guide) => {
        this.busy = false;
        this.updated.emit(guide);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to reorder products.');
      },
    });
  }
}
