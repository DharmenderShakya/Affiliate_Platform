import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';
import { Category } from '../../../category/models/category.model';
import { Brand } from '../../../brand/models/brand.model';
import { ProductFilter, DEFAULT_PRODUCT_FILTER } from '../../models/product-filter.model';

@Component({
  selector: 'app-product-filter',
  templateUrl: './product-filter.component.html',
  styleUrls: ['./product-filter.component.scss'],
  standalone: false,
})
export class ProductFilterComponent implements OnInit, OnDestroy {
  @Input() categoryOptions: Category[] = [];
  @Input() brandOptions: Brand[] = [];
  @Output() readonly filterChange = new EventEmitter<ProductFilter>();

  readonly form: FormGroup;
  private readonly destroy$ = new Subject<void>();

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.nonNullable.group({ ...DEFAULT_PRODUCT_FILTER });
  }

  ngOnInit(): void {
    this.form.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged((a, b) => JSON.stringify(a) === JSON.stringify(b)),
        takeUntil(this.destroy$),
      )
      .subscribe((value) => this.filterChange.emit(value as ProductFilter));
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onClear(): void {
    this.form.reset({ ...DEFAULT_PRODUCT_FILTER });
  }
}
