import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AI_CONTENT_TYPE_LABELS, AI_PROVIDER_TYPE_OPTIONS, PromptTemplate } from '../../models/prompt-template.model';
import { PromptTemplateRequest, PromptTemplateUpdateRequest } from '../../models/prompt-template-request.model';

/**
 * Shared by the Add and Edit pages. promptText is only shown (and required) when creating - the
 * backend's update endpoint never touches prompt text, only metadata; editing the prompt itself
 * goes through the template's version history instead.
 */
@Component({
  selector: 'app-prompt-template-form',
  templateUrl: './prompt-template-form.component.html',
  styleUrls: ['./prompt-template-form.component.scss'],
  standalone: false,
})
export class PromptTemplateFormComponent implements OnChanges {
  @Input() template: PromptTemplate | null = null;
  @Input() showPromptText = false;
  @Input() submitting = false;
  @Input() serverError: string | null = null;

  @Output() readonly formSubmit = new EventEmitter<PromptTemplateRequest | PromptTemplateUpdateRequest>();
  @Output() readonly cancelled = new EventEmitter<void>();

  readonly form: FormGroup;
  readonly contentTypeOptions = Object.entries(AI_CONTENT_TYPE_LABELS).map(([value, label]) => ({ value, label }));
  readonly providerTypeOptions = AI_PROVIDER_TYPE_OPTIONS;

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(150)]],
      contentType: ['BLOG_ARTICLE', Validators.required],
      providerType: [''],
      description: ['', Validators.maxLength(1000)],
      promptText: ['', [Validators.maxLength(8000)]],
      active: [true],
      defaultTemplate: [false],
    });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['template'] && this.template) {
      this.patchForm(this.template);
    }
    if (changes['showPromptText']) {
      const control = this.form.get('promptText')!;
      if (this.showPromptText) {
        control.addValidators(Validators.required);
      } else {
        control.clearValidators();
        control.addValidators(Validators.maxLength(8000));
      }
      control.updateValueAndValidity();
    }
  }

  get name() {
    return this.form.get('name')!;
  }

  get promptText() {
    return this.form.get('promptText')!;
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const base = {
      name: value.name.trim(),
      contentType: value.contentType,
      providerType: value.providerType || undefined,
      description: value.description?.trim() || undefined,
      active: value.active,
      defaultTemplate: value.defaultTemplate,
    };

    this.formSubmit.emit(this.showPromptText ? { ...base, promptText: value.promptText.trim() } : base);
  }

  onCancel(): void {
    this.cancelled.emit();
  }

  private patchForm(template: PromptTemplate): void {
    this.form.patchValue({
      name: template.name,
      contentType: template.contentType,
      providerType: template.providerType ?? '',
      description: template.description ?? '',
      active: template.active,
      defaultTemplate: template.defaultTemplate,
    });
  }
}
