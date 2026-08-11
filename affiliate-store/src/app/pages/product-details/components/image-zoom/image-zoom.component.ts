import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';

/** Hover-to-magnify product image, desktop only (mobile relies on the fullscreen preview instead). */
@Component({
  selector: 'app-image-zoom',
  templateUrl: './image-zoom.component.html',
  styleUrl: './image-zoom.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ImageZoomComponent {
  @Input({ required: true }) imageUrl!: string;
  @Input() alt = '';
  @Output() imageClick = new EventEmitter<void>();

  zoomActive = false;
  backgroundPosition = '50% 50%';

  onMouseMove(event: MouseEvent, container: HTMLElement): void {
    const rect = container.getBoundingClientRect();
    const x = ((event.clientX - rect.left) / rect.width) * 100;
    const y = ((event.clientY - rect.top) / rect.height) * 100;
    this.backgroundPosition = `${x}% ${y}%`;
  }

  onMouseEnter(): void {
    this.zoomActive = true;
  }

  onMouseLeave(): void {
    this.zoomActive = false;
  }
}
