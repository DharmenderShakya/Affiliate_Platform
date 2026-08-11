import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { PromptTemplate } from '../../models/prompt-template.model';
import { PromptTemplateUpdateRequest } from '../../models/prompt-template-request.model';
import { PromptTemplateService } from '../../services/prompt-template.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-prompt-template-edit',
  templateUrl: './prompt-template-edit.component.html',
  styleUrls: ['./prompt-template-edit.component.scss'],
  standalone: false,
})
export class PromptTemplateEditComponent implements OnInit {
  template: PromptTemplate | null = null;
  loading = true;
  submitting = false;
  errorMessage: string | null = null;

  private id!: string;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly promptTemplateService: PromptTemplateService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id')!;

    this.promptTemplateService.getById(this.id).subscribe({
      next: (template) => {
        this.template = template;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load prompt template.';
      },
    });
  }

  onSubmit(request: PromptTemplateUpdateRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.promptTemplateService.update(this.id, request).subscribe({
      next: (template) => {
        this.submitting = false;
        this.toast.success(`Prompt template "${template.name}" updated.`);
        this.router.navigate(['/prompt-templates', template.id]);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to update prompt template. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/prompt-templates']);
  }
}
