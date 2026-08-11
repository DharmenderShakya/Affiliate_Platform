import { Component, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Comparison } from '../../models/comparison.model';
import { ComparisonSeoMetadata, ComparisonSeoMetadataRequest } from '../../models/comparison-seo.model';
import { SchemaOrgComparisonResponse } from '../../models/comparison-schema.model';
import { ComparisonSeoService } from '../../services/comparison-seo.service';
import { ComparisonService } from '../../services/comparison.service';
import { ToastService } from '../../../../shared/services/toast.service';

const URL_PATTERN = /^https?:\/\/[^\s]+$/i;

/**
 * SEO tab: authors the one SeoMetadata record linked to this comparison
 * (entityType=COMPARISON) and previews the deterministic Schema.org ItemList
 * JSON-LD the backend generates from the comparison's compared products.
 */
@Component({
  selector: 'app-comparison-seo-tab',
  templateUrl: './comparison-seo-tab.component.html',
  styleUrls: ['./comparison-seo-tab.component.scss'],
  standalone: false,
})
export class ComparisonSeoTabComponent implements OnInit, OnChanges {
  @Input({ required: true }) comparison!: Comparison;

  readonly form: FormGroup;
  metadata: ComparisonSeoMetadata | null = null;
  loading = true;
  saving = false;

  schema: SchemaOrgComparisonResponse | null = null;
  schemaLoading = true;
  schemaError: string | null = null;

  private loadedComparisonId: string | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly seoService: ComparisonSeoService,
    private readonly comparisonService: ComparisonService,
    private readonly toast: ToastService,
  ) {
    this.form = this.fb.nonNullable.group({
      metaTitle: ['', [Validators.maxLength(60)]],
      metaDescription: ['', [Validators.maxLength(160)]],
      metaKeywords: ['', [Validators.maxLength(500)]],
      canonicalUrl: ['', [Validators.maxLength(500), Validators.pattern(URL_PATTERN)]],
      ogTitle: ['', [Validators.maxLength(70)]],
      ogDescription: ['', [Validators.maxLength(160)]],
      ogImageUrl: ['', [Validators.maxLength(500), Validators.pattern(URL_PATTERN)]],
    });
  }

  ngOnInit(): void {
    this.load();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['comparison'] && this.comparison && this.comparison.id !== this.loadedComparisonId) {
      this.load();
    }
  }

  get metaTitle() {
    return this.form.get('metaTitle')!;
  }

  get metaDescription() {
    return this.form.get('metaDescription')!;
  }

  get canonicalUrl() {
    return this.form.get('canonicalUrl')!;
  }

  get ogTitle() {
    return this.form.get('ogTitle')!;
  }

  get ogDescription() {
    return this.form.get('ogDescription')!;
  }

  get ogImageUrl() {
    return this.form.get('ogImageUrl')!;
  }

  get schemaJson(): string {
    return this.schema ? JSON.stringify(this.schema, null, 2) : '';
  }

  get serpTitle(): string {
    return (this.form.value.metaTitle as string)?.trim() || this.comparison.title;
  }

  get serpDescription(): string {
    return (this.form.value.metaDescription as string)?.trim() || this.comparison.excerpt || '';
  }

  onSave(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    this.saving = true;

    if (this.metadata) {
      const request: ComparisonSeoMetadataRequest = {
        entityType: 'COMPARISON',
        entityId: this.comparison.id,
        urlPath: this.metadata.urlPath ?? undefined,
        metaTitle: value.metaTitle.trim() || undefined,
        metaDescription: value.metaDescription.trim() || undefined,
        metaKeywords: value.metaKeywords.trim() || undefined,
        canonicalUrl: value.canonicalUrl.trim() || undefined,
        robotsIndex: this.metadata.robotsIndex,
        robotsFollow: this.metadata.robotsFollow,
        ogTitle: value.ogTitle.trim() || undefined,
        ogDescription: value.ogDescription.trim() || undefined,
        ogImageUrl: value.ogImageUrl.trim() || undefined,
        twitterTitle: this.metadata.twitterTitle ?? undefined,
        twitterDescription: this.metadata.twitterDescription ?? undefined,
        twitterImageUrl: this.metadata.twitterImageUrl ?? undefined,
      };

      this.seoService.update(this.metadata.id, request).subscribe({
        next: (metadata) => {
          this.saving = false;
          this.metadata = metadata;
          this.toast.success('SEO metadata updated.');
        },
        error: (error) => {
          this.saving = false;
          this.toast.error(error?.error?.message ?? 'Unable to update SEO metadata.');
        },
      });
    } else {
      const request: ComparisonSeoMetadataRequest = {
        entityType: 'COMPARISON',
        entityId: this.comparison.id,
        metaTitle: value.metaTitle.trim() || undefined,
        metaDescription: value.metaDescription.trim() || undefined,
        metaKeywords: value.metaKeywords.trim() || undefined,
        canonicalUrl: value.canonicalUrl.trim() || undefined,
        ogTitle: value.ogTitle.trim() || undefined,
        ogDescription: value.ogDescription.trim() || undefined,
        ogImageUrl: value.ogImageUrl.trim() || undefined,
      };

      this.seoService.create(request).subscribe({
        next: (metadata) => {
          this.saving = false;
          this.metadata = metadata;
          this.toast.success('SEO metadata created.');
        },
        error: (error) => {
          this.saving = false;
          this.toast.error(error?.error?.message ?? 'Unable to create SEO metadata.');
        },
      });
    }
  }

  private load(): void {
    this.loadedComparisonId = this.comparison.id;
    this.loading = true;

    this.seoService.getByComparisonId(this.comparison.id).subscribe({
      next: (metadata) => {
        this.metadata = metadata;
        this.loading = false;
        this.patchForm(metadata);
      },
      error: () => {
        this.metadata = null;
        this.loading = false;
        this.patchForm(null);
      },
    });

    this.schemaLoading = true;
    this.schemaError = null;
    this.comparisonService.getSchema(this.comparison.id).subscribe({
      next: (schema) => {
        this.schema = schema;
        this.schemaLoading = false;
      },
      error: (error) => {
        this.schemaLoading = false;
        this.schemaError = error?.error?.message ?? 'Unable to load schema preview.';
      },
    });
  }

  private patchForm(metadata: ComparisonSeoMetadata | null): void {
    if (metadata) {
      this.form.patchValue({
        metaTitle: metadata.metaTitle ?? '',
        metaDescription: metadata.metaDescription ?? '',
        metaKeywords: metadata.metaKeywords ?? '',
        canonicalUrl: metadata.canonicalUrl ?? '',
        ogTitle: metadata.ogTitle ?? '',
        ogDescription: metadata.ogDescription ?? '',
        ogImageUrl: metadata.ogImageUrl ?? '',
      });
    } else {
      this.form.patchValue({
        metaTitle: this.comparison.title,
        metaDescription: this.comparison.excerpt ?? '',
        metaKeywords: '',
        canonicalUrl: '',
        ogTitle: this.comparison.title,
        ogDescription: this.comparison.excerpt ?? '',
        ogImageUrl: this.comparison.featuredImageUrl ?? '',
      });
    }
  }
}
