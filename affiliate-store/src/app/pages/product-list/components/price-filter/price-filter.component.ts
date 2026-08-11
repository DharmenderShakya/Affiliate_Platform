import { ChangeDetectionStrategy, Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { FormControl, FormGroup } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, takeUntil } from 'rxjs/operators';

export interface PriceRange {
  minPrice?: number;
  maxPrice?: number;
}

/** UI-only slider bounds — affiliate-api has no "min/max price in catalog" endpoint, so this is just a reasonable slider range, not a data claim. */
const SLIDER_MIN = 0;
const SLIDER_MAX = 5000;

@Component({
  selector: 'app-price-filter',
  templateUrl: './price-filter.component.html',
  styleUrl: './price-filter.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PriceFilterComponent implements OnInit, OnChanges, OnDestroy {
  @Input() minPrice: number | null = null;
  @Input() maxPrice: number | null = null;
  @Output() priceChange = new EventEmitter<PriceRange>();

  readonly sliderMin = SLIDER_MIN;
  readonly sliderMax = SLIDER_MAX;

  readonly form = new FormGroup({
    minPrice: new FormControl<number>(SLIDER_MIN, { nonNullable: true }),
    maxPrice: new FormControl<number>(SLIDER_MAX, { nonNullable: true }),
  });

  private readonly destroy$ = new Subject<void>();

  ngOnInit(): void {
    this.form.valueChanges.pipe(debounceTime(400), takeUntil(this.destroy$)).subscribe((value) => {
      const min = value.minPrice ?? SLIDER_MIN;
      const max = value.maxPrice ?? SLIDER_MAX;
      this.priceChange.emit({
        minPrice: min > SLIDER_MIN ? min : undefined,
        maxPrice: max < SLIDER_MAX ? max : undefined,
      });
    });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['minPrice'] || changes['maxPrice']) {
      this.form.setValue(
        { minPrice: this.minPrice ?? SLIDER_MIN, maxPrice: this.maxPrice ?? SLIDER_MAX },
        { emitEvent: false },
      );
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
