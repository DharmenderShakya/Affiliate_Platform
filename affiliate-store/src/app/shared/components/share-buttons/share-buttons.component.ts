import { isPlatformBrowser } from '@angular/common';
import { ChangeDetectionStrategy, Component, Inject, Input, PLATFORM_ID } from '@angular/core';

/**
 * Generic share widget — takes any public URL + title, so it works for
 * product pages as well as Wishlist/Compare/Recently-Viewed items. Lives in
 * SharedModule (not a feature module) precisely so every feature module can
 * reuse it without creating cross-module import cycles.
 */
@Component({
  selector: 'app-share-buttons',
  templateUrl: './share-buttons.component.html',
  styleUrl: './share-buttons.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ShareButtonsComponent {
  @Input({ required: true }) url!: string;
  @Input({ required: true }) title!: string;

  copied = false;
  private readonly isBrowser: boolean;

  constructor(@Inject(PLATFORM_ID) platformId: object) {
    this.isBrowser = isPlatformBrowser(platformId);
  }

  get canUseNativeShare(): boolean {
    return this.isBrowser && typeof navigator !== 'undefined' && !!navigator.share;
  }

  get facebookUrl(): string {
    return `https://www.facebook.com/sharer/sharer.php?u=${encodeURIComponent(this.url)}`;
  }

  get twitterUrl(): string {
    return `https://twitter.com/intent/tweet?url=${encodeURIComponent(this.url)}&text=${encodeURIComponent(this.title)}`;
  }

  get linkedInUrl(): string {
    return `https://www.linkedin.com/sharing/share-offsite/?url=${encodeURIComponent(this.url)}`;
  }

  get whatsAppUrl(): string {
    return `https://wa.me/?text=${encodeURIComponent(this.title + ' ' + this.url)}`;
  }

  async shareNative(): Promise<void> {
    if (!this.canUseNativeShare) {
      return;
    }
    try {
      await navigator.share({ title: this.title, url: this.url });
    } catch {
      // User cancelled the native share sheet — not an error.
    }
  }

  async copyLink(): Promise<void> {
    if (!this.isBrowser) {
      return;
    }
    try {
      await navigator.clipboard.writeText(this.url);
      this.copied = true;
      setTimeout(() => (this.copied = false), 2000);
    } catch {
      // Clipboard permission denied — non-critical, just don't show the confirmation.
    }
  }
}
