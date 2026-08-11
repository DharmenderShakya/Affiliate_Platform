import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Brand } from '../../models/brand.model';
import { BrandRequest } from '../../models/brand-request.model';

const SLUG_PATTERN = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;
const URL_PATTERN = /^https?:\/\/[^\s]+$/i;
const IMAGE_URL_PATTERN = /^https?:\/\/[^\s]+\.(jpg|jpeg|png|gif|svg|webp)(\?[^\s]*)?$/i;

@Component({
  selector: 'app-brand-form',
  templateUrl: './brand-form.component.html',
  styleUrls: ['./brand-form.component.scss'],
  standalone: false,
})
export class BrandFormComponent implements OnChanges {
  @Input() brand: Brand | null = null;
  @Input() submitting = false;
  @Input() serverError: string | null = null;

  @Output() readonly formSubmit = new EventEmitter<BrandRequest>();
  @Output() readonly cancelled = new EventEmitter<void>();

  readonly form: FormGroup;

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(150)]],
      slug: ['', [Validators.maxLength(180), Validators.pattern(SLUG_PATTERN)]],
      description: ['', [Validators.maxLength(1000)]],
      logoUrl: ['', [Validators.maxLength(500), Validators.pattern(IMAGE_URL_PATTERN)]],
      bannerUrl: ['', [Validators.maxLength(500), Validators.pattern(IMAGE_URL_PATTERN)]],
      websiteUrl: ['', [Validators.maxLength(500), Validators.pattern(URL_PATTERN)]],
      displayOrder: [0, [Validators.required, Validators.min(0)]],
      active: [true],
    });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['brand'] && this.brand) {
      this.patchForm(this.brand);
    }
  }

  get name() {
    return this.form.get('name')!;
  }

  get slug() {
    return this.form.get('slug')!;
  }

  get description() {
    return this.form.get('description')!;
  }

  get logoUrl() {
    return this.form.get('logoUrl')!;
  }

  get bannerUrl() {
    return this.form.get('bannerUrl')!;
  }

  get websiteUrl() {
    return this.form.get('websiteUrl')!;
  }

  get displayOrder() {
    return this.form.get('displayOrder')!;
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const request: BrandRequest = {
      name: value.name.trim(),
      slug: value.slug?.trim() || undefined,
      description: value.description?.trim() || undefined,
      logoUrl: value.logoUrl?.trim() || undefined,
      bannerUrl: value.bannerUrl?.trim() || undefined,
      websiteUrl: value.websiteUrl?.trim() || undefined,
      displayOrder: value.displayOrder,
      active: value.active,
    };

    this.formSubmit.emit(request);
  }

  onCancel(): void {
    this.cancelled.emit();
  }

  private patchForm(brand: Brand): void {
    this.form.patchValue({
      name: brand.name,
      slug: brand.slug,
      description: brand.description ?? '',
      logoUrl: brand.logoUrl ?? '',
      bannerUrl: brand.bannerUrl ?? '',
      websiteUrl: brand.websiteUrl ?? '',
      displayOrder: brand.displayOrder,
      active: brand.active,
    });
  }
}
