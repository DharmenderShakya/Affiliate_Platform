import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { Comparison } from '../../models/comparison.model';
import { ComparisonRequest } from '../../models/comparison-request.model';
import { BlogTagSummary } from '../../../blog/models/blog-tag-summary.model';
import { BlogArticleService } from '../../../blog/services/blog-article.service';
import { Category } from '../../../category/models/category.model';
import { CategoryService } from '../../../category/services/category.service';

const SLUG_PATTERN = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;
const URL_PATTERN = /^https?:\/\/[^\s]+$/i;

@Component({
  selector: 'app-comparison-form',
  templateUrl: './comparison-form.component.html',
  styleUrls: ['./comparison-form.component.scss'],
  standalone: false,
})
export class ComparisonFormComponent implements OnInit, OnChanges {
  @Input() comparison: Comparison | null = null;
  @Input() submitting = false;
  @Input() savingDraft = false;
  @Input() serverError: string | null = null;
  @Input() showSaveAsDraft = false;

  @Output() readonly formSubmit = new EventEmitter<ComparisonRequest>();
  @Output() readonly saveAsDraft = new EventEmitter<ComparisonRequest>();
  @Output() readonly cancelled = new EventEmitter<void>();

  readonly form: FormGroup;
  categoryOptions: Category[] = [];
  tagOptions: BlogTagSummary[] = [];
  loadingOptions = true;

  constructor(
    private readonly fb: FormBuilder,
    private readonly categoryService: CategoryService,
    private readonly blogArticleService: BlogArticleService,
  ) {
    this.form = this.fb.group({
      title: ['', [Validators.required, Validators.maxLength(250)]],
      slug: ['', [Validators.maxLength(280), Validators.pattern(SLUG_PATTERN)]],
      excerpt: ['', [Validators.maxLength(500)]],
      content: ['', [Validators.required]],
      featuredImageUrl: ['', [Validators.maxLength(500), Validators.pattern(URL_PATTERN)]],
      categoryId: [null as string | null],
      tagIds: [[] as string[]],
      featured: [false],
    });
  }

  ngOnInit(): void {
    forkJoin({
      categories: this.categoryService.getAll(),
      tags: this.blogArticleService.getTags(),
    }).subscribe({
      next: ({ categories, tags }) => {
        this.categoryOptions = categories;
        this.tagOptions = tags;
        this.loadingOptions = false;
      },
      error: () => (this.loadingOptions = false),
    });

    if (this.comparison) {
      this.patchForm(this.comparison);
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['comparison'] && this.comparison) {
      this.patchForm(this.comparison);
    }
  }

  get title() {
    return this.form.get('title')!;
  }

  get slug() {
    return this.form.get('slug')!;
  }

  get excerpt() {
    return this.form.get('excerpt')!;
  }

  get content() {
    return this.form.get('content')!;
  }

  get featuredImageUrl() {
    return this.form.get('featuredImageUrl')!;
  }

  isTagSelected(tagId: string): boolean {
    const selected: string[] = this.form.value.tagIds ?? [];
    return selected.includes(tagId);
  }

  onTagToggle(tagId: string, checked: boolean): void {
    const current: string[] = this.form.value.tagIds ?? [];
    const next = checked ? [...current, tagId] : current.filter((id) => id !== tagId);
    this.form.patchValue({ tagIds: next });
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.formSubmit.emit(this.buildRequest());
  }

  onSaveAsDraft(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saveAsDraft.emit(this.buildRequest());
  }

  onCancel(): void {
    this.cancelled.emit();
  }

  private buildRequest(): ComparisonRequest {
    const value = this.form.getRawValue();
    return {
      title: value.title.trim(),
      slug: value.slug?.trim() || undefined,
      excerpt: value.excerpt?.trim() || undefined,
      content: value.content,
      featuredImageUrl: value.featuredImageUrl?.trim() || undefined,
      categoryId: value.categoryId || null,
      tagIds: value.tagIds ?? [],
      featured: value.featured,
    };
  }

  private patchForm(comparison: Comparison): void {
    this.form.patchValue({
      title: comparison.title,
      slug: comparison.slug,
      excerpt: comparison.excerpt ?? '',
      content: comparison.content,
      featuredImageUrl: comparison.featuredImageUrl ?? '',
      categoryId: comparison.categoryId,
      tagIds: comparison.tags.map((tag) => tag.id),
      featured: comparison.featured,
    });
  }
}
