import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { BlogArticleRequest } from '../../models/blog-article-request.model';
import { BlogArticleService } from '../../services/blog-article.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-blog-add',
  templateUrl: './blog-add.component.html',
  styleUrls: ['./blog-add.component.scss'],
  standalone: false,
})
export class BlogAddComponent {
  submitting = false;
  errorMessage: string | null = null;

  constructor(
    private readonly blogArticleService: BlogArticleService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  onSubmit(request: BlogArticleRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.blogArticleService.create(request).subscribe({
      next: (article) => {
        this.submitting = false;
        this.toast.success(`Article "${article.title}" created as a draft.`);
        this.router.navigate(['/blog', article.id]);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to create article. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/blog']);
  }
}
