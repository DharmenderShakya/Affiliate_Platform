import { Component } from '@angular/core';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-footer',
  templateUrl: './footer.component.html',
  styleUrl: './footer.component.scss',
  standalone: false,
})
export class FooterComponent {
  readonly siteName = environment.siteName;
  readonly currentYear = new Date().getFullYear();

  readonly quickLinks = [
    { label: 'Home', path: '/' },
    { label: 'Categories', path: '/categories' },
    { label: 'Brands', path: '/brands' },
    { label: 'Deals', path: '/deals' },
  ];

  readonly resourceLinks = [
    { label: 'Blog', path: '/blog' },
    { label: 'Buying Guides', path: '/buying-guides' },
    { label: 'Compare Products', path: '/compare' },
  ];
}
