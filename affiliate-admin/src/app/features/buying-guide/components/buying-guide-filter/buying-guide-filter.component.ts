import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';
import { Category } from '../../../category/models/category.model';
import { BlogTagSummary } from '../../../blog/models/blog-tag-summary.model';
import { BuyingGuideFilter, DEFAULT_BUYING_GUIDE_FILTER } from '../../models/buying-guide-filter.model';

@Component({
  selector: 'app-buying-guide-filter',
  templateUrl: './buying-guide-filter.component.html',
  styleUrls: ['./buying-guide-filter.component.scss'],
  standalone: false,
})
export class BuyingGuideFilterComponent implements OnInit, OnDestroy {
  @Input() categoryOptions: Category[] = [];
  @Input() tagOptions: BlogTagSummary[] = [];
  @Output() readonly filterChange = new EventEmitter<BuyingGuideFilter>();

  readonly form: FormGroup;
  private readonly destroy$ = new Subject<void>();

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.nonNullable.group({ ...DEFAULT_BUYING_GUIDE_FILTER });
  }

  ngOnInit(): void {
    this.form.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged((a, b) => JSON.stringify(a) === JSON.stringify(b)),
        takeUntil(this.destroy$),
      )
      .subscribe((value) => this.filterChange.emit(value as BuyingGuideFilter));
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onClear(): void {
    this.form.reset({ ...DEFAULT_BUYING_GUIDE_FILTER });
  }
}
