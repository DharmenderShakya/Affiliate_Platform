import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { FormControl } from '@angular/forms';
import { Router } from '@angular/router';
import { of, Subject } from 'rxjs';
import { catchError, debounceTime, distinctUntilChanged, switchMap, takeUntil } from 'rxjs/operators';
import { Product } from '../../../../shared/models/product.model';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';
import { ProductCatalogService } from '../../services/product-catalog.service';
import { RecentSearchService } from '../../services/recent-search.service';

/**
 * Richer search box for the listing pages (auto-suggestion, recent/popular
 * searches) - distinct from the simple nav-bar search in the layout shell.
 */
@Component({
  selector: 'app-product-search-bar',
  templateUrl: './search-bar.component.html',
  styleUrl: './search-bar.component.scss',
  standalone: false,
})
export class SearchBarComponent implements OnInit, OnDestroy {
  @Input() initialValue = '';
  @Input() categories: StoreCategorySummary[] = [];
  @Output() searchSubmit = new EventEmitter<string>();

  readonly searchControl = new FormControl('', { nonNullable: true });
  suggestions: Product[] = [];
  suggestionsLoading = false;
  showDropdown = false;
  recentSearches: string[] = [];

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly catalogService: ProductCatalogService,
    private readonly recentSearchService: RecentSearchService,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    this.searchControl.setValue(this.initialValue, { emitEvent: false });
    this.recentSearches = this.recentSearchService.getAll();

    this.searchControl.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        switchMap((term) => {
          const trimmed = term.trim();
          if (trimmed.length < 2) {
            this.suggestionsLoading = false;
            return of(null);
          }
          this.suggestionsLoading = true;
          return this.catalogService
            .search({ search: trimmed, page: 0, size: 5 })
            .pipe(catchError(() => of(null)));
        }),
        takeUntil(this.destroy$),
      )
      .subscribe((result) => {
        this.suggestionsLoading = false;
        this.suggestions = result?.content ?? [];
      });
  }

  get popularCategories(): StoreCategorySummary[] {
    return [...this.categories].sort((a, b) => b.productCount - a.productCount).slice(0, 6);
  }

  onFocus(): void {
    this.showDropdown = true;
  }

  onBlur(): void {
    // Delayed so a click on a suggestion/chip registers before the dropdown hides.
    setTimeout(() => (this.showDropdown = false), 150);
  }

  submit(term?: string): void {
    const value = (term ?? this.searchControl.value).trim();
    if (!value) {
      return;
    }
    this.recentSearchService.add(value);
    this.recentSearches = this.recentSearchService.getAll();
    this.showDropdown = false;
    this.searchControl.setValue(value, { emitEvent: false });
    this.searchSubmit.emit(value);
  }

  selectSuggestion(product: Product): void {
    this.recentSearchService.add(product.name);
    this.showDropdown = false;
    this.router.navigate(['/product', product.slug]);
  }

  clearRecent(): void {
    this.recentSearchService.clear();
    this.recentSearches = [];
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
