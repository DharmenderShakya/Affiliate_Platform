import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Brand } from '../../models/brand.model';
import { BrandService } from '../../services/brand.service';

@Component({
  selector: 'app-brand-view',
  templateUrl: './brand-view.component.html',
  styleUrls: ['./brand-view.component.scss'],
  standalone: false,
})
export class BrandViewComponent implements OnInit {
  brand: Brand | null = null;
  loading = true;
  errorMessage: string | null = null;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly brandService: BrandService,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.brandService.getById(id).subscribe({
      next: (brand) => {
        this.brand = brand;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load brand.';
      },
    });
  }

  onEdit(): void {
    if (this.brand) {
      this.router.navigate(['/brands', this.brand.id, 'edit']);
    }
  }

  onBack(): void {
    this.router.navigate(['/brands']);
  }
}
