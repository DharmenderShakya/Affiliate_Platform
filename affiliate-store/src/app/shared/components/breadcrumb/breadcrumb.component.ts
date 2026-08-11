import { Component, Input } from '@angular/core';
import { BreadcrumbItem } from '../../models/breadcrumb-item.model';

@Component({
  selector: 'app-breadcrumb',
  templateUrl: './breadcrumb.component.html',
  styleUrl: './breadcrumb.component.scss',
  standalone: false,
})
export class BreadcrumbComponent {
  @Input() items: BreadcrumbItem[] = [];
  @Input() homeLabel = 'Home';
  @Input() showHome = true;

  get trail(): BreadcrumbItem[] {
    return this.showHome ? [{ label: this.homeLabel, url: '/' }, ...this.items] : this.items;
  }
}
