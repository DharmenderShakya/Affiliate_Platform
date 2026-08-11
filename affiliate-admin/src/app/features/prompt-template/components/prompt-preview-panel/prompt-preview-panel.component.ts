import { Component, Input } from '@angular/core';
import { FormArray, FormBuilder, FormGroup } from '@angular/forms';
import { PromptPreviewResponse } from '../../models/prompt-preview.model';
import { PromptTemplateService } from '../../services/prompt-template.service';
import { ToastService } from '../../../../shared/services/toast.service';

/** Dry-run preview: fill in {{variable}} values and render the current version's prompt text - no AI provider is called. */
@Component({
  selector: 'app-prompt-preview-panel',
  templateUrl: './prompt-preview-panel.component.html',
  styleUrls: ['./prompt-preview-panel.component.scss'],
  standalone: false,
})
export class PromptPreviewPanelComponent {
  @Input({ required: true }) templateId!: string;

  readonly form: FormGroup;
  previewing = false;
  result: PromptPreviewResponse | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly promptTemplateService: PromptTemplateService,
    private readonly toast: ToastService,
  ) {
    this.form = this.fb.group({ variables: this.fb.array([]) });
    this.onAddVariable();
  }

  get variables(): FormArray {
    return this.form.get('variables') as FormArray;
  }

  onAddVariable(): void {
    this.variables.push(this.fb.group({ key: [''], value: [''] }));
  }

  onRemoveVariable(index: number): void {
    this.variables.removeAt(index);
  }

  onPreview(): void {
    const variables: Record<string, string> = {};
    for (const row of this.variables.value as { key: string; value: string }[]) {
      if (row.key?.trim()) {
        variables[row.key.trim()] = row.value ?? '';
      }
    }

    this.previewing = true;
    this.result = null;

    this.promptTemplateService.preview(this.templateId, { variables }).subscribe({
      next: (response) => {
        this.previewing = false;
        this.result = response;
      },
      error: (error) => {
        this.previewing = false;
        this.toast.error(error?.error?.message ?? 'Unable to render the preview.');
      },
    });
  }
}
