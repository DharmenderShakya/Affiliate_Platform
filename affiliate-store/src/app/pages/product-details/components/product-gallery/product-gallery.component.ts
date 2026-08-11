import { isPlatformBrowser } from '@angular/common';
import { ChangeDetectionStrategy, Component, Inject, Input, OnChanges, PLATFORM_ID } from '@angular/core';
import { ProductImage } from '../../models/product-image.model';

declare const bootstrap: { Modal: new (el: Element) => { show(): void; hide(): void } };

const MODAL_ID = 'productGalleryFullscreenModal';

@Component({
  selector: 'app-product-gallery',
  templateUrl: './product-gallery.component.html',
  styleUrl: './product-gallery.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductGalleryComponent implements OnChanges {
  @Input() images: ProductImage[] = [];
  @Input() fallbackImageUrl: string | null = null;
  @Input() productName = '';

  readonly modalId = MODAL_ID;
  activeImage: ProductImage | null = null;
  private readonly isBrowser: boolean;

  constructor(@Inject(PLATFORM_ID) platformId: object) {
    this.isBrowser = isPlatformBrowser(platformId);
  }

  ngOnChanges(): void {
    if (this.images.length > 0 && !this.images.some((img) => img.id === this.activeImage?.id)) {
      this.activeImage = this.images.find((img) => img.primary) ?? this.images[0];
    }
  }

  get displayImageUrl(): string | null {
    return this.activeImage?.imageUrl ?? this.fallbackImageUrl;
  }

  selectThumbnail(image: ProductImage): void {
    this.activeImage = image;
  }

  openFullscreen(): void {
    if (!this.isBrowser || !this.displayImageUrl) {
      return;
    }
    const el = document.getElementById(this.modalId);
    if (el) {
      new bootstrap.Modal(el).show();
    }
  }
}
