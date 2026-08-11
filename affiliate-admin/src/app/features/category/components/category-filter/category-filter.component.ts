import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';
import { Category } from '../../models/category.model';
import { CategoryFilter, DEFAULT_CATEGORY_FILTER } from '../../models/category-filter.model';

@Component({
  selector: 'app-category-filter',
  templateUrl: './category-filter.component.html',
  styleUrls: ['./category-filter.component.scss'],
  standalone: false,
})
export class CategoryFilterComponent implements OnInit, OnDestroy {
  @Input() parentOptions: Category[] = [];
  @Output() readonly filterChange = new EventEmitter<CategoryFilter>();

  readonly form: FormGroup;
  private readonly destroy$ = new Subject<void>();

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.nonNullable.group({ ...DEFAULT_CATEGORY_FILTER });
  }

  ngOnInit(): void {
    this.form.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged((a, b) => JSON.stringify(a) === JSON.stringify(b)),
        takeUntil(this.destroy$),
      )
      .subscribe((value) => this.filterChange.emit(value as CategoryFilter));
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onClear(): void {
    this.form.reset({ ...DEFAULT_CATEGORY_FILTER });
  }
}
