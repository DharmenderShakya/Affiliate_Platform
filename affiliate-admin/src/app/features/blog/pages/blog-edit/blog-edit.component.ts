import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { BlogArticle } from '../../models/blog-article.model';
import { BlogArticleRequest } from '../../models/blog-article-request.model';
import { BlogArticleService } from '../../services/blog-article.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-blog-edit',
  templateUrl: './blog-edit.component.html',
  styleUrls: ['./blog-edit.component.scss'],
  standalone: false,
})
export class BlogEditComponent implements OnInit {
  article: BlogArticle | null = null;
  loading = true;
  submitting = false;
  savingDraft = false;
  errorMessage: string | null = null;

  private id!: string;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly blogArticleService: BlogArticleService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id')!;

    this.blogArticleService.getById(this.id).subscribe({
      next: (article) => {
        this.article = article;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load article.';
      },
    });
  }

  onSubmit(request: BlogArticleRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.blogArticleService.update(this.id, request).subscribe({
      next: (article) => {
        this.submitting = false;
        this.toast.success(`Article "${article.title}" updated successfully.`);
        this.router.navigate(['/blog', article.id]);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to update article. Please try again.';
      },
    });
  }

  onSaveAsDraft(request: BlogArticleRequest): void {
    this.savingDraft = true;
    this.errorMessage = null;

    this.blogArticleService.saveDraft(this.id, request).subscribe({
      next: (article) => {
        this.savingDraft = false;
        this.toast.success(`Article "${article.title}" saved as a draft.`);
        this.router.navigate(['/blog', article.id]);
      },
      error: (error) => {
        this.savingDraft = false;
        this.errorMessage = error?.error?.message ?? 'Unable to save draft. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/blog']);
  }
}
