import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ProsConsItem } from '../../models/pros-cons-item.model';

@Component({
  selector: 'app-cons-list',
  templateUrl: './cons-list.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ConsListComponent {
  @Input() items: ProsConsItem[] = [];

  trackById(_index: number, item: ProsConsItem): string {
    return item.id;
  }
}
