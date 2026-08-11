import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ComparisonProduct } from '../../models/comparison.model';
import { ComparisonScore } from '../../models/comparison-score.model';
import { ProductService } from '../../../product/services/product.service';

const MAX_RATING = 5;

/**
 * Score card comparing each product's overall catalog rating and price, as Bootstrap progress
 * bars. The backend has no per-category scoring (comfort/performance/durability/...) for
 * compared products - only each product's own `rating` (0-5) and price, so those are what this
 * card actually shows. Ratings aren't included on the comparison's product entries, so they're
 * resolved here with one lookup per compared product.
 */
@Component({
  selector: 'app-comparison-score-card',
  templateUrl: './comparison-score-card.component.html',
  styleUrls: ['./comparison-score-card.component.scss'],
  standalone: false,
})
export class ComparisonScoreCardComponent implements OnChanges {
  @Input() products: ComparisonProduct[] = [];

  scores: ComparisonScore[] = [];
  loading = true;

  constructor(private readonly productService: ProductService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['products']) {
      this.loadScores();
    }
  }

  private loadScores(): void {
    if (this.products.length === 0) {
      this.scores = [];
      this.loading = false;
      return;
    }

    this.loading = true;
    const lookups = this.products.map((product) =>
      this.productService.getById(product.productId).pipe(catchError(() => of(null))),
    );

    forkJoin(lookups).subscribe((results) => {
      const bestPrice = Math.min(...this.products.map((p) => p.productPrice));
      const topRating = Math.max(...results.map((r) => r?.rating ?? 0));

      this.scores = this.products
        .map((product, index): ComparisonScore => {
          const rating = results[index]?.rating ?? null;
          return {
            comparisonProductId: product.id,
            productId: product.productId,
            productName: product.productName,
            productImageUrl: product.productImageUrl,
            highlightLabel: product.highlightLabel,
            rating,
            ratingPercent: rating != null ? Math.round((rating / MAX_RATING) * 100) : 0,
            price: product.productPrice,
            isBestPrice: product.productPrice === bestPrice,
            isTopRated: rating != null && topRating > 0 && rating === topRating,
          };
        })
        .sort((a, b) => (b.rating ?? 0) - (a.rating ?? 0));
      this.loading = false;
    });
  }
}
