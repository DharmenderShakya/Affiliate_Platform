import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormControl } from '@angular/forms';
import { NavigationEnd, PRIMARY_OUTLET, Router } from '@angular/router';
import { of, Subject } from 'rxjs';
import { catchError, debounceTime, distinctUntilChanged, filter, switchMap, takeUntil } from 'rxjs/operators';
import { RecentSearchService } from '../../../pages/product-list/services/recent-search.service';
import { SearchSuggestion } from '../../models/search-suggestion.model';
import { SearchService } from '../../services/search.service';

const DEBOUNCE_MS = 300;
const MIN_QUERY_LENGTH = 2;

/**
 * Site-wide search box, always visible in the header (declared eagerly in
 * LayoutModule rather than the lazy SearchModule, same reason the old
 * layout/search-bar it replaces was eager). Handles typing, suggestions,
 * keyboard navigation and submits to /search?q=... — the actual results
 * page (filters/sort/pagination) lives in the lazy-loaded Search module.
 */
@Component({
  selector: 'app-global-search',
  templateUrl: './global-search.component.html',
  styleUrl: './global-search.component.scss',
  standalone: false,
})
export class GlobalSearchComponent implements OnInit, OnDestroy {
  readonly queryControl = new FormControl('', { nonNullable: true });

  suggestions: SearchSuggestion[] = [];
  recentSearches: string[] = [];
  suggestionsLoading = false;
  isOpen = false;
  activeIndex = -1;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly router: Router,
    private readonly searchService: SearchService,
    private readonly recentSearchService: RecentSearchService,
  ) {}

  ngOnInit(): void {
    this.syncFromUrl(this.router.url);
    this.recentSearches = this.recentSearchService.getAll();

    this.router.events
      .pipe(
        filter((event): event is NavigationEnd => event instanceof NavigationEnd),
        takeUntil(this.destroy$),
      )
      .subscribe((event) => this.syncFromUrl(event.urlAfterRedirects));

    this.queryControl.valueChanges
      .pipe(
        debounceTime(DEBOUNCE_MS),
        distinctUntilChanged(),
        switchMap((term) => {
          const trimmed = term.trim();
          if (trimmed.length < MIN_QUERY_LENGTH) {
            this.suggestionsLoading = false;
            return of<SearchSuggestion[]>([]);
          }
          this.suggestionsLoading = true;
          return this.searchService.suggest(trimmed).pipe(catchError(() => of<SearchSuggestion[]>([])));
        }),
        takeUntil(this.destroy$),
      )
      .subscribe((results) => {
        this.suggestionsLoading = false;
        this.suggestions = results;
        this.activeIndex = -1;
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onFocus(): void {
    this.isOpen = true;
  }

  onBlur(): void {
    // Delayed so a click on a suggestion/chip registers before the dropdown hides.
    setTimeout(() => (this.isOpen = false), 150);
  }

  onKeydown(event: KeyboardEvent): void {
    switch (event.key) {
      case 'ArrowDown':
        if (this.suggestions.length === 0) {
          return;
        }
        event.preventDefault();
        this.isOpen = true;
        this.activeIndex = (this.activeIndex + 1) % this.suggestions.length;
        break;
      case 'ArrowUp':
        if (this.suggestions.length === 0) {
          return;
        }
        event.preventDefault();
        this.isOpen = true;
        this.activeIndex = this.activeIndex <= 0 ? this.suggestions.length - 1 : this.activeIndex - 1;
        break;
      case 'Enter':
        if (this.activeIndex >= 0 && this.suggestions[this.activeIndex]) {
          event.preventDefault();
          this.selectSuggestion(this.suggestions[this.activeIndex]);
        }
        break;
      case 'Escape':
        this.isOpen = false;
        this.activeIndex = -1;
        break;
    }
  }

  submit(term?: string): void {
    const value = (term ?? this.queryControl.value).trim();
    if (!value) {
      return;
    }
    this.recentSearchService.add(value);
    this.recentSearches = this.recentSearchService.getAll();
    this.isOpen = false;
    this.activeIndex = -1;
    this.queryControl.setValue(value, { emitEvent: false });
    this.router.navigate(['/search'], { queryParams: { q: value } });
  }

  selectSuggestion(suggestion: SearchSuggestion): void {
    this.recentSearchService.add(suggestion.title);
    this.recentSearches = this.recentSearchService.getAll();
    this.isOpen = false;
    this.activeIndex = -1;
    this.router.navigate(suggestion.routerLink);
  }

  selectRecent(term: string): void {
    this.submit(term);
  }

  clearRecent(): void {
    this.recentSearchService.clear();
    this.recentSearches = [];
  }

  clear(): void {
    this.queryControl.setValue('');
    this.suggestions = [];
    this.activeIndex = -1;
  }

  private syncFromUrl(url: string): void {
    const tree = this.router.parseUrl(url);
    const isSearchPage = tree.root.children[PRIMARY_OUTLET]?.segments.some((segment) => segment.path === 'search') ?? false;
    if (!isSearchPage) {
      return;
    }
    const q = (tree.queryParams['q'] as string | undefined) ?? '';
    if (q !== this.queryControl.value) {
      this.queryControl.setValue(q, { emitEvent: false });
    }
  }
}
