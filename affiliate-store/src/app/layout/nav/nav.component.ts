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
    { label: 'Home', path: '/', exact: true },
    { label: 'Products', path: '/products' },
    { label: 'Categories', path: '/categories' },
    { label: 'Brands', path: '/brands' },
    { label: 'Deals', path: '/deals' },
    { label: 'Blog', path: '/blog' },
    { label: 'Buying Guides', path: '/buying-guides' },
    { label: 'Compare', path: '/compare' },
  ];
}
