import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AiGenerationRequest } from '../../models/ai-generation-request.model';
import { GENERATEABLE_CONTENT_TYPES, GenerateableContentType } from '../../models/ai-generate-request.model';
import { AiProvider } from '../../models/ai-provider.model';
import { AiService } from '../../services/ai.service';
import { ToastService } from '../../../../shared/services/toast.service';

/** Direct tester for the six /ai/generate-* endpoints - pick a content type, write a prompt, submit, review the result. */
@Component({
  selector: 'app-ai-generate-content-form',
  templateUrl: './ai-generate-content-form.component.html',
  styleUrls: ['./ai-generate-content-form.component.scss'],
  standalone: false,
})
export class AiGenerateContentFormComponent implements OnInit {
  readonly contentTypeOptions = GENERATEABLE_CONTENT_TYPES;

  readonly form: FormGroup;
  providerOptions: AiProvider[] = [];
  loadingProviders = true;
  generating = false;
  result: AiGenerationRequest | null = null;
  serverError: string | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly aiService: AiService,
    private readonly toast: ToastService,
  ) {
    this.form = this.fb.nonNullable.group({
      contentType: ['BLOG_ARTICLE' as GenerateableContentType, Validators.required],
      referenceId: [''],
      aiProviderId: [''],
      prompt: ['', [Validators.required, Validators.maxLength(4000)]],
    });
  }

  ngOnInit(): void {
    this.aiService.getProviders().subscribe({
      next: (providers) => {
        this.providerOptions = providers;
        this.loadingProviders = false;
      },
      error: () => (this.loadingProviders = false),
    });
  }

  get prompt() {
    return this.form.get('prompt')!;
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    this.generating = true;
    this.serverError = null;
    this.result = null;

    this.aiService
      .generate(value.contentType, {
        referenceId: value.referenceId?.trim() || undefined,
        aiProviderId: value.aiProviderId?.trim() || undefined,
        prompt: value.prompt.trim(),
      })
      .subscribe({
        next: (request) => {
          this.generating = false;
          this.result = request;
          if (request.status === 'FAILED') {
            this.toast.error(request.errorMessage ?? 'Generation failed.');
          } else {
            this.toast.success('Content generated.');
          }
        },
        error: (error) => {
          this.generating = false;
          this.serverError = error?.error?.message ?? 'Unable to generate content.';
        },
      });
  }
}
