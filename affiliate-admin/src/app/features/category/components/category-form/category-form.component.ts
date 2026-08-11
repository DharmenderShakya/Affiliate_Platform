import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Category } from '../../models/category.model';
import { CategoryRequest } from '../../models/category-request.model';
import { CategoryService } from '../../services/category.service';

const SLUG_PATTERN = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;

@Component({
  selector: 'app-category-form',
  templateUrl: './category-form.component.html',
  styleUrls: ['./category-form.component.scss'],
  standalone: false,
})
export class CategoryFormComponent implements OnInit, OnChanges {
  @Input() category: Category | null = null;
  @Input() submitting = false;
  @Input() serverError: string | null = null;

  @Output() readonly formSubmit = new EventEmitter<CategoryRequest>();
  @Output() readonly cancelled = new EventEmitter<void>();

  readonly form: FormGroup;
  parentOptions: Category[] = [];
  loadingParents = true;

  constructor(
    private readonly fb: FormBuilder,
    private readonly categoryService: CategoryService,
  ) {
    this.form = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(150)]],
      slug: ['', [Validators.maxLength(180), Validators.pattern(SLUG_PATTERN)]],
      description: ['', [Validators.maxLength(1000)]],
      imageUrl: ['', [Validators.maxLength(500)]],
      parentId: [null as string | null],
      displayOrder: [0, [Validators.required, Validators.min(0)]],
      active: [true],
    });
  }

  ngOnInit(): void {
    this.categoryService.getAll().subscribe({
      next: (categories) => {
        this.parentOptions = categories.filter((category) => category.id !== this.category?.id);
        this.loadingParents = false;
      },
      error: () => (this.loadingParents = false),
    });

    if (this.category) {
      this.patchForm(this.category);
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['category'] && this.category) {
      this.patchForm(this.category);
      this.parentOptions = this.parentOptions.filter((category) => category.id !== this.category?.id);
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

  get imageUrl() {
    return this.form.get('imageUrl')!;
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
    const request: CategoryRequest = {
      name: value.name.trim(),
      slug: value.slug?.trim() || undefined,
      description: value.description?.trim() || undefined,
      imageUrl: value.imageUrl?.trim() || undefined,
      parentId: value.parentId || null,
      displayOrder: value.displayOrder,
      active: value.active,
    };

    this.formSubmit.emit(request);
  }

  onCancel(): void {
    this.cancelled.emit();
  }

  private patchForm(category: Category): void {
    this.form.patchValue({
      name: category.name,
      slug: category.slug,
      description: category.description ?? '',
      imageUrl: category.imageUrl ?? '',
      parentId: category.parentId,
      displayOrder: category.displayOrder,
      active: category.active,
    });
  }
}
