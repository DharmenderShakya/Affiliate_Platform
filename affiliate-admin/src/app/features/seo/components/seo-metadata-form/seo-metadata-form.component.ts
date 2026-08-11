import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { SeoEntityType, SeoMetadata } from '../../models/seo-metadata.model';
import { SeoMetadataRequest } from '../../models/seo-metadata-request.model';
import { SeoValidationResult } from '../../models/seo-validation.model';
import { SeoService } from '../../services/seo.service';
import { ToastService } from '../../../../shared/services/toast.service';

const URL_PATTERN = /^https?:\/\/[^\s]+$/i;
const TITLE_PATTERN = /Title:\s*(.+)/i;
const DESCRIPTION_PATTERN = /Description:\s*(.+)/i;

export type SeoEditorMode = 'entity' | 'custom-page' | 'record';

interface AiSuggestionState {
  title: string | null;
  description: string | null;
  raw: string | null;
  error: string | null;
}

/**
 * The core SEO editor: one reactive form covering every SeoMetadataRequest field, backed
 * directly by the /seo endpoints. Handles all three ways this module can reach a record:
 *  - 'entity': entityType+entityId are known (from the entity picker) - loads the existing
 *    record via GET /seo/entity/{type}/{id}, or falls back to a blank create form on 404.
 *  - 'custom-page': always a blank create form for entityType=CUSTOM_PAGE (no entityId).
 *  - 'record': a specific metadata id is known (the dashboard's "open by id" lookup, the only
 *    way to reach an existing CUSTOM_PAGE record) - loads it via GET /seo/{id} directly.
 */
@Component({
  selector: 'app-seo-metadata-form',
  templateUrl: './seo-metadata-form.component.html',
  styleUrls: ['./seo-metadata-form.component.scss'],
  standalone: false,
})
export class SeoMetadataFormComponent implements OnInit {
  @Input({ required: true }) mode!: SeoEditorMode;
  @Input() entityType: SeoEntityType | null = null;
  @Input() entityId: string | null = null;
  @Input() metadataId: string | null = null;

  @Output() readonly saved = new EventEmitter<SeoMetadata>();
  /** Fires once the initial load resolves, with the existing record or null if none exists yet - lets the host page populate its header before the admin has saved anything. */
  @Output() readonly loaded = new EventEmitter<SeoMetadata | null>();

  readonly form: FormGroup;
  loading = true;
  saving = false;
  generatingSlug = false;
  generatingCanonical = false;
  checkingDuplicate = false;
  aiGenerating = false;

  existing: SeoMetadata | null = null;
  serverError: string | null = null;
  validation: SeoValidationResult | null = null;
  duplicateResult: boolean | null = null;
  aiSuggestion: AiSuggestionState | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly seoService: SeoService,
    private readonly toast: ToastService,
  ) {
    this.form = this.fb.nonNullable.group({
      pageTitle: [''],
      urlPath: ['', [Validators.maxLength(500)]],
      metaTitle: ['', [Validators.maxLength(70)]],
      metaDescription: ['', [Validators.maxLength(160)]],
      metaKeywords: ['', [Validators.maxLength(500)]],
      canonicalUrl: ['', [Validators.maxLength(500), Validators.pattern(URL_PATTERN)]],
      robotsIndex: [true],
      robotsFollow: [true],
      ogTitle: ['', [Validators.maxLength(70)]],
      ogDescription: ['', [Validators.maxLength(160)]],
      ogImageUrl: ['', [Validators.maxLength(500), Validators.pattern(URL_PATTERN)]],
      twitterTitle: ['', [Validators.maxLength(70)]],
      twitterDescription: ['', [Validators.maxLength(160)]],
      twitterImageUrl: ['', [Validators.maxLength(500), Validators.pattern(URL_PATTERN)]],
    });
  }

  ngOnInit(): void {
    if (this.mode === 'custom-page') {
      this.form.get('pageTitle')!.addValidators([Validators.required, Validators.maxLength(250)]);
      this.form.get('pageTitle')!.updateValueAndValidity();
    }
    this.load();
  }

  get isCustomPage(): boolean {
    return this.mode === 'custom-page';
  }

  get canUseAi(): boolean {
    return !!this.effectiveEntityType && this.effectiveEntityType !== 'CUSTOM_PAGE' && !!this.effectiveEntityId;
  }

  get effectiveEntityType(): SeoEntityType | null {
    return this.entityType ?? this.existing?.entityType ?? null;
  }

  get effectiveEntityId(): string | null {
    return this.entityId ?? this.existing?.entityId ?? null;
  }

  get pageTitle() {
    return this.form.get('pageTitle')!;
  }

  get urlPath() {
    return this.form.get('urlPath')!;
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

  get twitterTitle() {
    return this.form.get('twitterTitle')!;
  }

  get twitterDescription() {
    return this.form.get('twitterDescription')!;
  }

  get twitterImageUrl() {
    return this.form.get('twitterImageUrl')!;
  }

  get serpTitle(): string {
    return (this.form.value.metaTitle as string)?.trim() || (this.form.value.pageTitle as string)?.trim() || '(no title yet)';
  }

  get serpUrl(): string {
    return (this.form.value.canonicalUrl as string)?.trim() || (this.form.value.urlPath as string)?.trim() || 'example.com/...';
  }

  onGenerateSlug(): void {
    if (!this.effectiveEntityType) {
      return;
    }
    if (this.isCustomPage && this.pageTitle.invalid) {
      this.pageTitle.markAsTouched();
      return;
    }

    this.generatingSlug = true;
    const titleOverride = this.isCustomPage ? this.form.value.pageTitle?.trim() : undefined;
    this.seoService.generateSlug(this.effectiveEntityType, this.effectiveEntityId ?? undefined, titleOverride).subscribe({
      next: (path) => {
        this.generatingSlug = false;
        this.form.patchValue({ urlPath: path });
      },
      error: (error) => {
        this.generatingSlug = false;
        this.toast.error(error?.error?.message ?? 'Unable to generate a URL path.');
      },
    });
  }

  onGenerateCanonical(): void {
    const path = (this.form.value.urlPath as string)?.trim();
    if (!path) {
      this.toast.error('Generate or enter a URL path first.');
      return;
    }

    this.generatingCanonical = true;
    this.seoService.generateCanonicalUrl(path).subscribe({
      next: (url) => {
        this.generatingCanonical = false;
        this.form.patchValue({ canonicalUrl: url });
      },
      error: (error) => {
        this.generatingCanonical = false;
        this.toast.error(error?.error?.message ?? 'Unable to generate a canonical URL.');
      },
    });
  }

  onCheckDuplicate(): void {
    this.checkingDuplicate = true;
    this.duplicateResult = null;

    this.seoService
      .isDuplicate(
        this.effectiveEntityType ?? undefined,
        this.effectiveEntityId ?? undefined,
        (this.form.value.urlPath as string)?.trim() || undefined,
        this.existing?.id,
      )
      .subscribe({
        next: (isDuplicate) => {
          this.checkingDuplicate = false;
          this.duplicateResult = isDuplicate;
        },
        error: (error) => {
          this.checkingDuplicate = false;
          this.toast.error(error?.error?.message ?? 'Unable to check for duplicates.');
        },
      });
  }

  onAiGenerate(): void {
    if (!this.canUseAi || !this.effectiveEntityType || !this.effectiveEntityId) {
      return;
    }

    this.aiGenerating = true;
    this.aiSuggestion = null;

    this.seoService.generateAiSeo(this.effectiveEntityType, this.effectiveEntityId).subscribe({
      next: (generation) => {
        this.aiGenerating = false;
        if (generation.status === 'COMPLETED' && generation.generatedContent) {
          this.aiSuggestion = {
            title: this.extract(TITLE_PATTERN, generation.generatedContent),
            description: this.extract(DESCRIPTION_PATTERN, generation.generatedContent),
            raw: generation.generatedContent,
            error: null,
          };
        } else {
          this.aiSuggestion = {
            title: null,
            description: null,
            raw: generation.generatedContent,
            error: generation.errorMessage ?? `Generation is ${generation.status.toLowerCase()}.`,
          };
        }
      },
      error: (error) => {
        this.aiGenerating = false;
        this.toast.error(error?.error?.message ?? 'Unable to generate an AI suggestion.');
      },
    });
  }

  onApplyAiSuggestion(): void {
    if (!this.aiSuggestion) {
      return;
    }
    this.form.patchValue({
      metaTitle: this.aiSuggestion.title ? this.truncate(this.aiSuggestion.title, 70) : this.form.value.metaTitle,
      metaDescription: this.aiSuggestion.description
        ? this.truncate(this.aiSuggestion.description, 160)
        : this.form.value.metaDescription,
    });
    this.toast.success('AI suggestion applied - review before saving.');
  }

  onSave(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    if (!this.effectiveEntityType) {
      return;
    }

    const request = this.buildRequest();
    this.saving = true;
    this.serverError = null;
    this.validation = null;

    this.seoService.validate(request).subscribe({
      next: (result) => {
        this.validation = result;
        if (!result.valid) {
          this.saving = false;
          return;
        }
        this.persist(request);
      },
      error: (error) => {
        this.saving = false;
        this.toast.error(error?.error?.message ?? 'Unable to validate SEO metadata.');
      },
    });
  }

  private persist(request: SeoMetadataRequest): void {
    const save$ = this.existing ? this.seoService.update(this.existing.id, request) : this.seoService.create(request);

    save$.subscribe({
      next: (metadata) => {
        this.saving = false;
        this.existing = metadata;
        this.patchForm(metadata);
        this.saved.emit(metadata);
        this.toast.success('SEO metadata saved.');
      },
      error: (error) => {
        this.saving = false;
        this.serverError = error?.error?.message ?? 'Unable to save SEO metadata.';
      },
    });
  }

  private load(): void {
    this.loading = true;

    if (this.mode === 'record' && this.metadataId) {
      this.seoService.getById(this.metadataId).subscribe({
        next: (metadata) => {
          this.existing = metadata;
          this.patchForm(metadata);
          this.loading = false;
          this.loaded.emit(metadata);
        },
        error: (error) => {
          this.loading = false;
          this.serverError = error?.error?.message ?? 'Unable to load SEO metadata.';
          this.loaded.emit(null);
        },
      });
    } else if (this.mode === 'entity' && this.entityType && this.entityId) {
      this.seoService.getByEntity(this.entityType, this.entityId).subscribe({
        next: (metadata) => {
          this.existing = metadata;
          this.patchForm(metadata);
          this.loading = false;
          this.loaded.emit(metadata);
        },
        error: () => {
          this.existing = null;
          this.loading = false;
          this.loaded.emit(null);
        },
      });
    } else {
      this.existing = null;
      this.loading = false;
      this.loaded.emit(null);
    }
  }

  private buildRequest(): SeoMetadataRequest {
    const value = this.form.getRawValue();
    return {
      entityType: this.effectiveEntityType!,
      entityId: this.isCustomPage ? undefined : this.effectiveEntityId ?? undefined,
      urlPath: value.urlPath?.trim() || undefined,
      metaTitle: value.metaTitle?.trim() || undefined,
      metaDescription: value.metaDescription?.trim() || undefined,
      metaKeywords: value.metaKeywords?.trim() || undefined,
      canonicalUrl: value.canonicalUrl?.trim() || undefined,
      robotsIndex: value.robotsIndex,
      robotsFollow: value.robotsFollow,
      ogTitle: value.ogTitle?.trim() || undefined,
      ogDescription: value.ogDescription?.trim() || undefined,
      ogImageUrl: value.ogImageUrl?.trim() || undefined,
      twitterTitle: value.twitterTitle?.trim() || undefined,
      twitterDescription: value.twitterDescription?.trim() || undefined,
      twitterImageUrl: value.twitterImageUrl?.trim() || undefined,
    };
  }

  private patchForm(metadata: SeoMetadata): void {
    this.form.patchValue({
      urlPath: metadata.urlPath ?? '',
      metaTitle: metadata.metaTitle ?? '',
      metaDescription: metadata.metaDescription ?? '',
      metaKeywords: metadata.metaKeywords ?? '',
      canonicalUrl: metadata.canonicalUrl ?? '',
      robotsIndex: metadata.robotsIndex,
      robotsFollow: metadata.robotsFollow,
      ogTitle: metadata.ogTitle ?? '',
      ogDescription: metadata.ogDescription ?? '',
      ogImageUrl: metadata.ogImageUrl ?? '',
      twitterTitle: metadata.twitterTitle ?? '',
      twitterDescription: metadata.twitterDescription ?? '',
      twitterImageUrl: metadata.twitterImageUrl ?? '',
    });
  }

  private extract(pattern: RegExp, text: string): string | null {
    const match = text.match(pattern);
    return match ? match[1].trim() : null;
  }

  private truncate(text: string, max: number): string {
    return text.length > max ? text.slice(0, max) : text;
  }
}
