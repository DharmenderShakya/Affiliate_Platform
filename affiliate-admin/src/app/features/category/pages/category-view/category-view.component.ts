import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Category } from '../../models/category.model';
import { CategoryService } from '../../services/category.service';

@Component({
  selector: 'app-category-view',
  templateUrl: './category-view.component.html',
  styleUrls: ['./category-view.component.scss'],
  standalone: false,
})
export class CategoryViewComponent implements OnInit {
  category: Category | null = null;
  children: Category[] = [];
  loading = true;
  errorMessage: string | null = null;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly categoryService: CategoryService,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.categoryService.getById(id).subscribe({
      next: (category) => {
        this.category = category;
        this.loading = false;
        this.loadChildren(id);
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load category.';
      },
    });
  }

  onEdit(): void {
    if (this.category) {
      this.router.navigate(['/categories', this.category.id, 'edit']);
    }
  }

  onBack(): void {
    this.router.navigate(['/categories']);
  }

  private loadChildren(id: string): void {
    this.categoryService.getAll().subscribe({
      next: (categories) => (this.children = categories.filter((category) => category.parentId === id)),
      error: () => undefined,
    });
  }
}
