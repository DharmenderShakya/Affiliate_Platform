import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-pagination',
  templateUrl: './pagination.component.html',
  styleUrl: './pagination.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PaginationComponent {
  /** 0-based current page index, matching Spring Data's Pageable. */
  @Input() page = 0;
  @Input() totalPages = 0;
  @Input() totalElements = 0;
  @Input() size = 24;

  @Output() pageChange = new EventEmitter<number>();
  @Output() sizeChange = new EventEmitter<number>();

  readonly sizeOptions = [12, 24, 48, 96];
  private readonly windowSize = 5;

  get visiblePages(): number[] {
    if (this.totalPages <= this.windowSize) {
      return Array.from({ length: this.totalPages }, (_, i) => i);
    }

    let start = Math.max(0, this.page - Math.floor(this.windowSize / 2));
    const end = Math.min(this.totalPages, start + this.windowSize);
    start = Math.max(0, end - this.windowSize);

    return Array.from({ length: end - start }, (_, i) => start + i);
  }

  get isFirst(): boolean {
    return this.page <= 0;
  }

  get isLast(): boolean {
    return this.page >= this.totalPages - 1;
  }

  get rangeStart(): number {
    return this.totalElements === 0 ? 0 : this.page * this.size + 1;
  }

  get rangeEnd(): number {
    return Math.min(this.totalElements, (this.page + 1) * this.size);
  }

  goTo(page: number): void {
    if (page < 0 || page > this.totalPages - 1 || page === this.page) {
      return;
    }
    this.pageChange.emit(page);
  }

  onSizeChange(value: string): void {
    this.sizeChange.emit(Number(value));
  }
}
