import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { PromptTemplateVersion } from '../../models/prompt-template-version.model';
import { PromptTemplateService } from '../../services/prompt-template.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-prompt-template-version-history',
  templateUrl: './prompt-template-version-history.component.html',
  styleUrls: ['./prompt-template-version-history.component.scss'],
  standalone: false,
})
export class PromptTemplateVersionHistoryComponent implements OnInit {
  @Input({ required: true }) templateId!: string;
  @Input() currentVersionNumber = 1;
  @Output() readonly versionCreated = new EventEmitter<void>();

  versions: PromptTemplateVersion[] = [];
  loading = true;

  addFormVisible = false;
  readonly form: FormGroup;
  submitting = false;

  expandedVersionId: string | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly promptTemplateService: PromptTemplateService,
    private readonly toast: ToastService,
  ) {
    this.form = this.fb.nonNullable.group({
      promptText: ['', [Validators.required, Validators.maxLength(8000)]],
      changeNotes: ['', Validators.maxLength(500)],
    });
  }

  ngOnInit(): void {
    this.load();
  }

  onOpenAddForm(): void {
    this.addFormVisible = true;
    this.form.reset({ promptText: '', changeNotes: '' });
  }

  onCancelAdd(): void {
    this.addFormVisible = false;
  }

  onToggleExpand(version: PromptTemplateVersion): void {
    this.expandedVersionId = this.expandedVersionId === version.id ? null : version.id;
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    this.submitting = true;

    this.promptTemplateService
      .createVersion(this.templateId, {
        promptText: value.promptText.trim(),
        changeNotes: value.changeNotes?.trim() || undefined,
      })
      .subscribe({
        next: (version) => {
          this.submitting = false;
          this.addFormVisible = false;
          this.toast.success(`Version ${version.versionNumber} created.`);
          this.versionCreated.emit();
          this.load();
        },
        error: (error) => {
          this.submitting = false;
          this.toast.error(error?.error?.message ?? 'Unable to create a new version.');
        },
      });
  }

  private load(): void {
    this.loading = true;
    this.promptTemplateService.getVersions(this.templateId).subscribe({
      next: (versions) => {
        this.versions = versions;
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }
}
