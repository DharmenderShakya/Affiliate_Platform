import { Component, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { BuyingGuide } from '../../models/buying-guide.model';
import {
  BuyingGuideSchemaOrgArticle,
  BuyingGuideSeoMetadata,
  BuyingGuideSeoMetadataRequest,
} from '../../models/buying-guide-seo.model';
import { BuyingGuideSeoService } from '../../services/buying-guide-seo.service';
import { BuyingGuideService } from '../../services/buying-guide.service';
import { ToastService } from '../../../../shared/services/toast.service';

const URL_PATTERN = /^https?:\/\/[^\s]+$/i;

/**
 * SEO tab: authors the one SeoMetadata record linked to this guide
 * (entityType=BUYING_GUIDE) and previews the deterministic Schema.org
 * Article JSON-LD the backend generates from the guide's own fields.
 */
@Component({
  selector: 'app-buying-guide-seo-tab',
  templateUrl: './buying-guide-seo-tab.component.html',
  styleUrls: ['./buying-guide-seo-tab.component.scss'],
  standalone: false,
})
export class BuyingGuideSeoTabComponent implements OnInit, OnChanges {
  @Input({ required: true }) guide!: BuyingGuide;

  readonly form: FormGroup;
  metadata: BuyingGuideSeoMetadata | null = null;
  loading = true;
  saving = false;

  schema: BuyingGuideSchemaOrgArticle | null = null;
  schemaLoading = true;
  schemaError: string | null = null;

  private loadedGuideId: string | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly seoService: BuyingGuideSeoService,
    private readonly buyingGuideService: BuyingGuideService,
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
    if (changes['guide'] && this.guide && this.guide.id !== this.loadedGuideId) {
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
    return (this.form.value.metaTitle as string)?.trim() || this.guide.title;
  }

  get serpDescription(): string {
    return (this.form.value.metaDescription as string)?.trim() || this.guide.excerpt || '';
  }

  onSave(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    this.saving = true;

    if (this.metadata) {
      const request: BuyingGuideSeoMetadataRequest = {
        entityType: 'BUYING_GUIDE',
        entityId: this.guide.id,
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
      const request: BuyingGuideSeoMetadataRequest = {
        entityType: 'BUYING_GUIDE',
        entityId: this.guide.id,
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
    this.loadedGuideId = this.guide.id;
    this.loading = true;

    this.seoService.getByGuideId(this.guide.id).subscribe({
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
    this.buyingGuideService.getSchema(this.guide.id).subscribe({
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

  private patchForm(metadata: BuyingGuideSeoMetadata | null): void {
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
        metaTitle: this.guide.title,
        metaDescription: this.guide.excerpt ?? '',
        metaKeywords: '',
        canonicalUrl: '',
        ogTitle: this.guide.title,
        ogDescription: this.guide.excerpt ?? '',
        ogImageUrl: this.guide.featuredImageUrl ?? '',
      });
    }
  }
}
