import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { ReviewItem } from '../../../../shared/models/review-item.model';
import { BrandDetailService } from '../../services/brand-detail.service';

const PAGE_SIZE = 5;

@Component({
  selector: 'app-brand-customer-reviews',
  templateUrl: './brand-customer-reviews.component.html',
  styleUrl: './brand-customer-reviews.component.scss',
  standalone: false,
})
export class BrandCustomerReviewsComponent implements OnChanges {
  @Input({ required: true }) slug!: string;

  reviews: ReviewItem[] = [];
  page = 0;
  totalPages = 0;
  totalElements = 0;
  loading = true;

  constructor(private readonly brandDetailService: BrandDetailService) {}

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
    this.brandDetailService.getReviews(this.slug, this.page, PAGE_SIZE).subscribe({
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
