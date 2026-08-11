import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { BlogArticle } from '../../models/blog-article.model';
import { BlogArticleRequest } from '../../models/blog-article-request.model';
import { BlogArticleService } from '../../services/blog-article.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-blog-view',
  templateUrl: './blog-view.component.html',
  styleUrls: ['./blog-view.component.scss'],
  standalone: false,
})
export class BlogViewComponent implements OnInit {
  article: BlogArticle | null = null;
  loading = true;
  errorMessage: string | null = null;
  workflowBusy = false;

  showScheduleForm = false;
  scheduleDate: string | null = null;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly blogArticleService: BlogArticleService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.blogArticleService.getById(id).subscribe({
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

  get canSubmitForReview(): boolean {
    return this.article?.status === 'DRAFT';
  }

  get canPublish(): boolean {
    return this.article?.status !== 'PUBLISHED';
  }

  get canSchedule(): boolean {
    return this.article?.status !== 'PUBLISHED';
  }

  get canRevertToDraft(): boolean {
    return this.article?.status !== 'DRAFT';
  }

  onEdit(): void {
    if (this.article) {
      this.router.navigate(['/blog', this.article.id, 'edit']);
    }
  }

  onBack(): void {
    this.router.navigate(['/blog']);
  }

  onSubmitForReview(): void {
    if (!this.article) {
      return;
    }
    this.workflowBusy = true;
    this.blogArticleService.submitForReview(this.article.id).subscribe({
      next: (updated) => {
        this.workflowBusy = false;
        this.article = updated;
        this.toast.success(`Article "${updated.title}" submitted for review.`);
      },
      error: (error) => {
        this.workflowBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to submit article for review.');
      },
    });
  }

  onPublish(): void {
    if (!this.article) {
      return;
    }
    this.workflowBusy = true;
    this.blogArticleService.publish(this.article.id).subscribe({
      next: (updated) => {
        this.workflowBusy = false;
        this.article = updated;
        this.toast.success(`Article "${updated.title}" published.`);
      },
      error: (error) => {
        this.workflowBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to publish article.');
      },
    });
  }

  onToggleScheduleForm(): void {
    this.showScheduleForm = !this.showScheduleForm;
  }

  onConfirmSchedule(): void {
    if (!this.article || !this.scheduleDate) {
      return;
    }

    const scheduledPublishAt = new Date(this.scheduleDate).toISOString();
    this.workflowBusy = true;

    this.blogArticleService.schedulePublication(this.article.id, { scheduledPublishAt }).subscribe({
      next: (updated) => {
        this.workflowBusy = false;
        this.article = updated;
        this.showScheduleForm = false;
        this.scheduleDate = null;
        this.toast.success(`Article "${updated.title}" scheduled for publication.`);
      },
      error: (error) => {
        this.workflowBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to schedule article.');
      },
    });
  }

  onRevertToDraft(): void {
    if (!this.article) {
      return;
    }

    const article = this.article;
    const request: BlogArticleRequest = {
      title: article.title,
      slug: article.slug,
      excerpt: article.excerpt ?? undefined,
      content: article.content,
      featuredImageUrl: article.featuredImageUrl ?? undefined,
      categoryId: article.categoryId,
      tagIds: article.tags.map((tag) => tag.id),
      featured: article.featured,
    };

    this.workflowBusy = true;
    this.blogArticleService.saveDraft(article.id, request).subscribe({
      next: (updated) => {
        this.workflowBusy = false;
        this.article = updated;
        this.toast.success(`Article "${updated.title}" reverted to draft.`);
      },
      error: (error) => {
        this.workflowBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to revert article to draft.');
      },
    });
  }
}
