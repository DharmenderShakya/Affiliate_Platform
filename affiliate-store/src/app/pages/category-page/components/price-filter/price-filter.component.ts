import { ChangeDetectionStrategy, Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { FormControl, FormGroup } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, takeUntil } from 'rxjs/operators';

export interface PriceRange {
  minPrice?: number;
  maxPrice?: number;
}

@Component({
  selector: 'app-category-price-filter',
  templateUrl: './price-filter.component.html',
  styleUrl: './price-filter.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PriceFilterComponent implements OnInit, OnChanges, OnDestroy {
  /** Category's real catalog bounds (from CategoryFiltersResponse), not a guessed UI-only slider range. */
  @Input() boundMin = 0;
  @Input() boundMax = 5000;
  @Input() minPrice: number | null = null;
  @Input() maxPrice: number | null = null;
  @Output() priceChange = new EventEmitter<PriceRange>();

  readonly form = new FormGroup({
    minPrice: new FormControl<number>(0, { nonNullable: true }),
    maxPrice: new FormControl<number>(0, { nonNullable: true }),
  });

  private readonly destroy$ = new Subject<void>();

  ngOnInit(): void {
    this.form.setValue({ minPrice: this.minPrice ?? this.boundMin, maxPrice: this.maxPrice ?? this.boundMax }, { emitEvent: false });

    this.form.valueChanges.pipe(debounceTime(400), takeUntil(this.destroy$)).subscribe((value) => {
      const min = value.minPrice ?? this.boundMin;
      const max = value.maxPrice ?? this.boundMax;
      this.priceChange.emit({
        minPrice: min > this.boundMin ? min : undefined,
        maxPrice: max < this.boundMax ? max : undefined,
      });
    });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['minPrice'] || changes['maxPrice']) {
      this.form.setValue(
        { minPrice: this.minPrice ?? this.boundMin, maxPrice: this.maxPrice ?? this.boundMax },
        { emitEvent: false },
      );
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
