import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap, takeUntil } from 'rxjs/operators';
import { Comparison, ComparisonProduct } from '../../models/comparison.model';
import { ComparisonService } from '../../services/comparison.service';
import { Product } from '../../../product/models/product.model';
import { ProductService } from '../../../product/services/product.service';
import { DEFAULT_PRODUCT_FILTER } from '../../../product/models/product-filter.model';
import { DEFAULT_PRODUCT_SORT } from '../../../product/models/product-sort.model';
import { ToastService } from '../../../../shared/services/toast.service';

/**
 * Manages the products included in a comparison. The backend supports an arbitrary-length list
 * (not a fixed left/right pair) - each entry has its own display order, an optional highlight
 * label (e.g. "Best Value") and note. A product already in the comparison is filtered out of the
 * search results so it can't be picked twice; the backend also rejects duplicates with a 409.
 */
@Component({
  selector: 'app-comparison-product-selector',
  templateUrl: './comparison-product-selector.component.html',
  styleUrls: ['./comparison-product-selector.component.scss'],
  standalone: false,
})
export class ComparisonProductSelectorComponent implements OnInit, OnDestroy {
  @Input({ required: true }) comparisonId!: string;
  @Input() products: ComparisonProduct[] = [];
  @Output() readonly updated = new EventEmitter<Comparison>();

  addFormVisible = false;
  searchTerm = '';
  searchResults: Product[] = [];
  searching = false;
  selectedProduct: Product | null = null;
  duplicateWarning = false;

  readonly addForm: FormGroup;
  editingItemId: string | null = null;
  readonly editForm: FormGroup;

  busy = false;

  private readonly search$ = new Subject<string>();
  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly fb: FormBuilder,
    private readonly comparisonService: ComparisonService,
    private readonly productService: ProductService,
    private readonly toast: ToastService,
  ) {
    this.addForm = this.fb.nonNullable.group({
      displayOrder: [0, [Validators.required, Validators.min(0)]],
      highlightLabel: [''],
      note: [''],
    });
    this.editForm = this.fb.nonNullable.group({
      displayOrder: [0, [Validators.required, Validators.min(0)]],
      highlightLabel: [''],
      note: [''],
    });
  }

  get sortedProducts(): ComparisonProduct[] {
    return [...this.products].sort((a, b) => a.displayOrder - b.displayOrder);
  }

  ngOnInit(): void {
    this.search$
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        switchMap((keyword) => {
          this.searching = true;
          return this.productService.search({ ...DEFAULT_PRODUCT_FILTER, keyword }, 0, 10, DEFAULT_PRODUCT_SORT);
        }),
        takeUntil(this.destroy$),
      )
      .subscribe({
        next: (result) => {
          this.searching = false;
          const existingIds = new Set(this.products.map((p) => p.productId));
          this.searchResults = result.content.filter((product) => !existingIds.has(product.id));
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
    this.duplicateWarning = false;
    this.searchTerm = '';
    this.searchResults = [];
    this.addForm.reset({ displayOrder: this.products.length, highlightLabel: '', note: '' });
  }

  onCancelAdd(): void {
    this.addFormVisible = false;
  }

  onSearchTermChange(term: string): void {
    this.searchTerm = term;
    this.duplicateWarning = false;
    this.search$.next(term);
  }

  onSelectProduct(product: Product): void {
    if (this.products.some((p) => p.productId === product.id)) {
      this.duplicateWarning = true;
      return;
    }
    this.selectedProduct = product;
    this.duplicateWarning = false;
    this.searchResults = [];
    this.searchTerm = product.name;
  }

  onConfirmAdd(): void {
    if (!this.selectedProduct || this.addForm.invalid) {
      this.addForm.markAllAsTouched();
      return;
    }
    if (this.products.some((p) => p.productId === this.selectedProduct!.id)) {
      this.duplicateWarning = true;
      return;
    }

    const value = this.addForm.getRawValue();
    this.busy = true;

    this.comparisonService
      .addProduct(this.comparisonId, {
        productId: this.selectedProduct.id,
        displayOrder: value.displayOrder,
        highlightLabel: value.highlightLabel.trim() || undefined,
        note: value.note.trim() || undefined,
      })
      .subscribe({
        next: (comparison) => {
          this.busy = false;
          this.addFormVisible = false;
          this.updated.emit(comparison);
          this.toast.success(`"${this.selectedProduct?.name}" added to the comparison.`);
        },
        error: (error) => {
          this.busy = false;
          if (error?.status === 409) {
            this.duplicateWarning = true;
          }
          this.toast.error(error?.error?.message ?? 'Unable to add product.');
        },
      });
  }

  onEdit(item: ComparisonProduct): void {
    this.editingItemId = item.id;
    this.editForm.reset({
      displayOrder: item.displayOrder,
      highlightLabel: item.highlightLabel ?? '',
      note: item.note ?? '',
    });
  }

  onCancelEdit(): void {
    this.editingItemId = null;
  }

  onSaveEdit(item: ComparisonProduct): void {
    if (this.editForm.invalid) {
      this.editForm.markAllAsTouched();
      return;
    }

    const value = this.editForm.getRawValue();
    this.busy = true;

    this.comparisonService
      .updateProduct(this.comparisonId, item.id, {
        productId: item.productId,
        displayOrder: value.displayOrder,
        highlightLabel: value.highlightLabel.trim() || undefined,
        note: value.note.trim() || undefined,
      })
      .subscribe({
        next: (comparison) => {
          this.busy = false;
          this.editingItemId = null;
          this.updated.emit(comparison);
          this.toast.success('Compared product updated.');
        },
        error: (error) => {
          this.busy = false;
          this.toast.error(error?.error?.message ?? 'Unable to update compared product.');
        },
      });
  }

  onRemove(item: ComparisonProduct): void {
    this.busy = true;
    this.comparisonService.removeProduct(this.comparisonId, item.id).subscribe({
      next: (comparison) => {
        this.busy = false;
        this.updated.emit(comparison);
        this.toast.success(`"${item.productName}" removed from the comparison.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to remove product.');
      },
    });
  }

  onMove(item: ComparisonProduct, direction: -1 | 1): void {
    const sorted = this.sortedProducts;
    const index = sorted.findIndex((p) => p.id === item.id);
    const targetIndex = index + direction;
    if (targetIndex < 0 || targetIndex >= sorted.length || this.busy) {
      return;
    }

    const target = sorted[targetIndex];
    this.busy = true;

    this.comparisonService
      .updateProduct(this.comparisonId, item.id, {
        productId: item.productId,
        displayOrder: target.displayOrder,
        highlightLabel: item.highlightLabel ?? undefined,
        note: item.note ?? undefined,
      })
      .subscribe({
        next: () =>
          this.comparisonService
            .updateProduct(this.comparisonId, target.id, {
              productId: target.productId,
              displayOrder: item.displayOrder,
              highlightLabel: target.highlightLabel ?? undefined,
              note: target.note ?? undefined,
            })
            .subscribe({
              next: (comparison) => {
                this.busy = false;
                this.updated.emit(comparison);
              },
              error: (error) => {
                this.busy = false;
                this.toast.error(error?.error?.message ?? 'Unable to reorder products.');
              },
            }),
        error: (error) => {
          this.busy = false;
          this.toast.error(error?.error?.message ?? 'Unable to reorder products.');
        },
      });
  }
}
