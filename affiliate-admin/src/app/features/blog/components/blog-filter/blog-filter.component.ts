import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';
import { Category } from '../../../category/models/category.model';
import { BlogTagSummary } from '../../models/blog-tag-summary.model';
import { BlogFilter, DEFAULT_BLOG_FILTER } from '../../models/blog-filter.model';

@Component({
  selector: 'app-blog-filter',
  templateUrl: './blog-filter.component.html',
  styleUrls: ['./blog-filter.component.scss'],
  standalone: false,
})
export class BlogFilterComponent implements OnInit, OnDestroy {
  @Input() categoryOptions: Category[] = [];
  @Input() tagOptions: BlogTagSummary[] = [];
  @Output() readonly filterChange = new EventEmitter<BlogFilter>();

  readonly form: FormGroup;
  private readonly destroy$ = new Subject<void>();

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.nonNullable.group({ ...DEFAULT_BLOG_FILTER });
  }

  ngOnInit(): void {
    this.form.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged((a, b) => JSON.stringify(a) === JSON.stringify(b)),
        takeUntil(this.destroy$),
      )
      .subscribe((value) => this.filterChange.emit(value as BlogFilter));
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onClear(): void {
    this.form.reset({ ...DEFAULT_BLOG_FILTER });
  }
}
