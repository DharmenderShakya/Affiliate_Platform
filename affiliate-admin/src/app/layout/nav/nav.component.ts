import { Component } from '@angular/core';

interface NavLink {
  label: string;
  path: string;
  exact?: boolean;
}

@Component({
  selector: 'app-nav',
  templateUrl: './nav.component.html',
  styleUrl: './nav.component.scss',
  standalone: false,
})
export class NavComponent {
  readonly navLinks: NavLink[] = [
    { label: 'Home', path: 'dashboard', exact: true },
    { label: 'Products', path: 'products' },
    { label: 'Categories', path: 'categories' },
    { label: 'Brands', path: 'brands' },
    { label: 'Seo', path: 'seo' },
    { label: 'Blog', path: 'blog' },
    { label: 'Buying Guides', path: 'buying-guides' },
    { label: 'Comparison', path: 'comparisons' },
    { label: 'Media', path: 'media' },
    { label: 'Prompt Template', path: 'prompt-templates' },
    { label: 'Setting', path: 'settings' }
  ];
}
