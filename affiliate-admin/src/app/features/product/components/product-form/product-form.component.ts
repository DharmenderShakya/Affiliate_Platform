import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  FormGroup,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { forkJoin } from 'rxjs';
import { Product } from '../../models/product.model';
import { ProductRequest } from '../../models/product-request.model';
import { Category } from '../../../category/models/category.model';
import { Brand } from '../../../brand/models/brand.model';
import { CategoryService } from '../../../category/services/category.service';
import { BrandService } from '../../../brand/services/brand.service';

const SLUG_PATTERN = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;
const URL_PATTERN = /^https?:\/\/[^\s]+$/i;
const DECIMAL_PATTERN = /^\d{1,10}(\.\d{1,2})?$/;

function discountPriceValidator(): ValidatorFn {
  return (group: AbstractControl): ValidationErrors | null => {
    const price = group.get('price')?.value;
    const discountPrice = group.get('discountPrice')?.value;

    if (discountPrice === null || discountPrice === '' || discountPrice === undefined) {
      return null;
    }

    return Number(discountPrice) < Number(price) ? null : { discountPriceTooHigh: true };
  };
}

@Component({
  selector: 'app-product-form',
  templateUrl: './product-form.component.html',
  styleUrls: ['./product-form.component.scss'],
  standalone: false,
})
export class ProductFormComponent implements OnInit, OnChanges {
  @Input() product: Product | null = null;
  @Input() submitting = false;
  @Input() serverError: string | null = null;

  @Output() readonly formSubmit = new EventEmitter<ProductRequest>();
  @Output() readonly cancelled = new EventEmitter<void>();

  readonly form: FormGroup;
  categoryOptions: Category[] = [];
  brandOptions: Brand[] = [];
  loadingOptions = true;

  constructor(
    private readonly fb: FormBuilder,
    private readonly categoryService: CategoryService,
    private readonly brandService: BrandService,
  ) {
    this.form = this.fb.group(
      {
        name: ['', [Validators.required, Validators.maxLength(200)]],
        slug: ['', [Validators.maxLength(220), Validators.pattern(SLUG_PATTERN)]],
        shortDescription: ['', [Validators.maxLength(500)]],
        description: ['', [Validators.maxLength(2000)]],
        sku: ['', [Validators.maxLength(100)]],
        price: [0, [Validators.required, Validators.min(0), Validators.pattern(DECIMAL_PATTERN)]],
        discountPrice: [null as number | null, [Validators.min(0), Validators.pattern(DECIMAL_PATTERN)]],
        affiliateUrl: ['', [Validators.required, Validators.maxLength(1000), Validators.pattern(URL_PATTERN)]],
        imageUrl: ['', [Validators.maxLength(500), Validators.pattern(URL_PATTERN)]],
        categoryId: [null as string | null],
        brandId: [null as string | null],
        rating: [null as number | null, [Validators.min(0), Validators.max(5)]],
        displayOrder: [0, [Validators.required, Validators.min(0)]],
        active: [true],
        featured: [false],
      },
      { validators: discountPriceValidator() },
    );
  }

  ngOnInit(): void {
    forkJoin({
      categories: this.categoryService.getAll(),
      brands: this.brandService.getAll(),
    }).subscribe({
      next: ({ categories, brands }) => {
        this.categoryOptions = categories;
        this.brandOptions = brands;
        this.loadingOptions = false;
      },
      error: () => (this.loadingOptions = false),
    });

    if (this.product) {
      this.patchForm(this.product);
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['product'] && this.product) {
      this.patchForm(this.product);
    }
  }

  get name() {
    return this.form.get('name')!;
  }

  get slug() {
    return this.form.get('slug')!;
  }

  get shortDescription() {
    return this.form.get('shortDescription')!;
  }

  get description() {
    return this.form.get('description')!;
  }

  get sku() {
    return this.form.get('sku')!;
  }

  get price() {
    return this.form.get('price')!;
  }

  get discountPrice() {
    return this.form.get('discountPrice')!;
  }

  get affiliateUrl() {
    return this.form.get('affiliateUrl')!;
  }

  get imageUrl() {
    return this.form.get('imageUrl')!;
  }

  get rating() {
    return this.form.get('rating')!;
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
    const request: ProductRequest = {
      name: value.name.trim(),
      slug: value.slug?.trim() || undefined,
      shortDescription: value.shortDescription?.trim() || undefined,
      description: value.description?.trim() || undefined,
      sku: value.sku?.trim() || undefined,
      price: value.price,
      discountPrice: value.discountPrice ?? undefined,
      affiliateUrl: value.affiliateUrl.trim(),
      imageUrl: value.imageUrl?.trim() || undefined,
      categoryId: value.categoryId || null,
      brandId: value.brandId || null,
      rating: value.rating ?? undefined,
      displayOrder: value.displayOrder,
      active: value.active,
      featured: value.featured,
    };

    this.formSubmit.emit(request);
  }

  onCancel(): void {
    this.cancelled.emit();
  }

  private patchForm(product: Product): void {
    this.form.patchValue({
      name: product.name,
      slug: product.slug,
      shortDescription: product.shortDescription ?? '',
      description: product.description ?? '',
      sku: product.sku ?? '',
      price: product.price,
      discountPrice: product.discountPrice,
      affiliateUrl: product.affiliateUrl,
      imageUrl: product.imageUrl ?? '',
      categoryId: product.categoryId,
      brandId: product.brandId,
      rating: product.rating,
      displayOrder: product.displayOrder,
      active: product.active,
      featured: product.featured,
    });
  }
}
