import { isPlatformBrowser } from '@angular/common';
import { ChangeDetectionStrategy, Component, Inject, Input, PLATFORM_ID } from '@angular/core';

/** Standard share-intent links (no user data collected/exposed) plus a browser-only Copy Link action. */
@Component({
  selector: 'app-social-share',
  templateUrl: './social-share.component.html',
  styleUrl: './social-share.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SocialShareComponent {
  @Input({ required: true }) url!: string;
  @Input({ required: true }) title!: string;

  copied = false;

  constructor(@Inject(PLATFORM_ID) private readonly platformId: object) {}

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
    return `https://wa.me/?text=${encodeURIComponent(`${this.title} ${this.url}`)}`;
  }

  copyLink(): void {
    if (!isPlatformBrowser(this.platformId) || !navigator.clipboard) {
      return;
    }
    navigator.clipboard.writeText(this.url).then(() => {
      this.copied = true;
      setTimeout(() => (this.copied = false), 2000);
    });
  }
}
