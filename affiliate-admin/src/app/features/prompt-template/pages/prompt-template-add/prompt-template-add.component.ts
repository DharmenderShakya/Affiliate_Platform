import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { PromptTemplateRequest, PromptTemplateUpdateRequest } from '../../models/prompt-template-request.model';
import { PromptTemplateService } from '../../services/prompt-template.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-prompt-template-add',
  templateUrl: './prompt-template-add.component.html',
  styleUrls: ['./prompt-template-add.component.scss'],
  standalone: false,
})
export class PromptTemplateAddComponent {
  submitting = false;
  errorMessage: string | null = null;

  constructor(
    private readonly promptTemplateService: PromptTemplateService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  /** The form always includes promptText here (showPromptText is fixed true on this page). */
  onSubmit(request: PromptTemplateRequest | PromptTemplateUpdateRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.promptTemplateService.create(request as PromptTemplateRequest).subscribe({
      next: (template) => {
        this.submitting = false;
        this.toast.success(`Prompt template "${template.name}" created.`);
        this.router.navigate(['/prompt-templates', template.id]);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to create prompt template. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/prompt-templates']);
  }
}
