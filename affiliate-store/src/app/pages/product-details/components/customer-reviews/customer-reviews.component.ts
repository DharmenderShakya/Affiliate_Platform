import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { ReviewItem } from '../../../../shared/models/review-item.model';
import { ProductDetailService } from '../../services/product-detail.service';

const PAGE_SIZE = 5;

@Component({
  selector: 'app-customer-reviews',
  templateUrl: './customer-reviews.component.html',
  standalone: false,
})
export class CustomerReviewsComponent implements OnChanges {
  @Input({ required: true }) slug!: string;
  @Input() overallRating: number | null = null;
  @Input() reviewCount = 0;

  reviews: ReviewItem[] = [];
  page = 0;
  totalPages = 0;
  totalElements = 0;
  loading = true;

  constructor(private readonly productDetailService: ProductDetailService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slug']) {
      this.page = 0;
      this.load();
    }
  }

  onPageChange(page: number): void {
    this.page = page;
    this.load();
  }

  private load(): void {
    this.loading = true;
    this.productDetailService.getReviews(this.slug, this.page, PAGE_SIZE).subscribe({
      next: (result) => {
        this.reviews = result.content;
        this.totalPages = result.totalPages;
        this.totalElements = result.totalElements;
        this.loading = false;
      },
      error: () => {
        this.reviews = [];
        this.loading = false;
      },
    });
  }
}
