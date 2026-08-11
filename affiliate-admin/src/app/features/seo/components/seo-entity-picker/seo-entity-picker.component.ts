import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap, takeUntil } from 'rxjs/operators';
import { SeoManagedEntityType } from '../../models/seo-metadata.model';
import { SeoEntityOption } from '../../models/seo-entity-option.model';
import { SeoEntityDirectoryService } from '../../services/seo-entity-directory.service';

const PAGE_SIZE = 10;

/** Keyword-searchable, paginated browser over one entity type's own records (Product/Category/...). */
@Component({
  selector: 'app-seo-entity-picker',
  templateUrl: './seo-entity-picker.component.html',
  styleUrls: ['./seo-entity-picker.component.scss'],
  standalone: false,
})
export class SeoEntityPickerComponent implements OnInit, OnChanges, OnDestroy {
  @Input({ required: true }) entityType!: SeoManagedEntityType;
  @Output() readonly opened = new EventEmitter<SeoEntityOption>();

  keyword = '';
  results: SeoEntityOption[] = [];
  loading = true;
  page = 0;
  totalElements = 0;
  totalPages = 0;

  private readonly keyword$ = new Subject<string>();
  private readonly destroy$ = new Subject<void>();

  constructor(private readonly directory: SeoEntityDirectoryService) {}

  ngOnInit(): void {
    this.keyword$
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        takeUntil(this.destroy$),
      )
      .subscribe((keyword) => {
        this.keyword = keyword;
        this.page = 0;
        this.load();
      });

    this.load();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['entityType'] && !changes['entityType'].firstChange) {
      this.keyword = '';
      this.page = 0;
      this.load();
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onKeywordChange(keyword: string): void {
    this.keyword$.next(keyword);
  }

  onPageChange(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.page = page;
      this.load();
    }
  }

  private load(): void {
    this.loading = true;
    this.directory.search(this.entityType, this.keyword, this.page, PAGE_SIZE).subscribe({
      next: (result) => {
        this.results = result.content;
        this.totalElements = result.totalElements;
        this.totalPages = result.totalPages;
        this.loading = false;
      },
      error: () => {
        this.results = [];
        this.loading = false;
      },
    });
  }
}
