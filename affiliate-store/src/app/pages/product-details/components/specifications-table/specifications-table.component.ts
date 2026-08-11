import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ProductSpecification } from '../../models/product-specification.model';

@Component({
  selector: 'app-specifications-table',
  templateUrl: './specifications-table.component.html',
  styleUrl: './specifications-table.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SpecificationsTableComponent {
  @Input() specifications: ProductSpecification[] = [];

  trackById(_index: number, spec: ProductSpecification): string {
    return spec.id;
  }
}
