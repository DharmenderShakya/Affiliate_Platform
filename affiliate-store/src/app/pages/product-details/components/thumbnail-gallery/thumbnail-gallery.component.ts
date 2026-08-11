import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { ProductImage } from '../../models/product-image.model';

@Component({
  selector: 'app-thumbnail-gallery',
  templateUrl: './thumbnail-gallery.component.html',
  styleUrl: './thumbnail-gallery.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ThumbnailGalleryComponent {
  @Input() images: ProductImage[] = [];
  @Input() activeImageId: string | null = null;
  @Output() thumbnailSelected = new EventEmitter<ProductImage>();

  trackById(_index: number, image: ProductImage): string {
    return image.id;
  }
}
