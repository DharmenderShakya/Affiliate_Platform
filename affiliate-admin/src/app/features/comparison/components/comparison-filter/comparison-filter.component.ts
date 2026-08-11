import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';
import { Category } from '../../../category/models/category.model';
import { BlogTagSummary } from '../../../blog/models/blog-tag-summary.model';
import { ComparisonFilter, DEFAULT_COMPARISON_FILTER } from '../../models/comparison-filter.model';

@Component({
  selector: 'app-comparison-filter',
  templateUrl: './comparison-filter.component.html',
  styleUrls: ['./comparison-filter.component.scss'],
  standalone: false,
})
export class ComparisonFilterComponent implements OnInit, OnDestroy {
  @Input() categoryOptions: Category[] = [];
  @Input() tagOptions: BlogTagSummary[] = [];
  @Output() readonly filterChange = new EventEmitter<ComparisonFilter>();

  readonly form: FormGroup;
  private readonly destroy$ = new Subject<void>();

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.nonNullable.group({ ...DEFAULT_COMPARISON_FILTER });
  }

  ngOnInit(): void {
    this.form.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged((a, b) => JSON.stringify(a) === JSON.stringify(b)),
        takeUntil(this.destroy$),
      )
      .subscribe((value) => this.filterChange.emit(value as ComparisonFilter));
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onClear(): void {
    this.form.reset({ ...DEFAULT_COMPARISON_FILTER });
  }
}
