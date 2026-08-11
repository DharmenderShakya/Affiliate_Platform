import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Comparison, ComparisonAttribute, ComparisonProduct } from '../../models/comparison.model';
import { ComparisonService } from '../../services/comparison.service';
import { ToastService } from '../../../../shared/services/toast.service';

/**
 * Renders the comparison table: one row per attribute, one column per compared product. The
 * backend builds these rows from each product's specifications/attributes via the
 * generate-table endpoint - there's no manual add/edit/delete/reorder for individual rows, so
 * this is a read-only grid with a single "Generate / Refresh Table" action.
 */
@Component({
  selector: 'app-comparison-table',
  templateUrl: './comparison-table.component.html',
  styleUrls: ['./comparison-table.component.scss'],
  standalone: false,
})
export class ComparisonTableComponent {
  @Input({ required: true }) comparisonId!: string;
  @Input() products: ComparisonProduct[] = [];
  @Input() attributes: ComparisonAttribute[] = [];
  @Output() readonly updated = new EventEmitter<Comparison>();

  generating = false;

  constructor(
    private readonly comparisonService: ComparisonService,
    private readonly toast: ToastService,
  ) {}

  get sortedProducts(): ComparisonProduct[] {
    return [...this.products].sort((a, b) => a.displayOrder - b.displayOrder);
  }

  get sortedAttributes(): ComparisonAttribute[] {
    return [...this.attributes].sort((a, b) => a.displayOrder - b.displayOrder);
  }

  valueFor(attribute: ComparisonAttribute, product: ComparisonProduct): string {
    return attribute.values.find((v) => v.comparisonProductId === product.id)?.value ?? '—';
  }

  onGenerateTable(): void {
    if (this.products.length < 2) {
      this.toast.error('Add at least two compared products before generating the table.');
      return;
    }

    this.generating = true;
    this.comparisonService.generateComparisonTable(this.comparisonId).subscribe({
      next: (comparison) => {
        this.generating = false;
        this.updated.emit(comparison);
        this.toast.success('Comparison table generated from the compared products’ specifications.');
      },
      error: (error) => {
        this.generating = false;
        this.toast.error(error?.error?.message ?? 'Unable to generate the comparison table.');
      },
    });
  }
}
