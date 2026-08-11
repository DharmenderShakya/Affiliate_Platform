import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { map } from 'rxjs/operators';
import { MediaModuleType } from '../../models/media.model';
import { MediaService } from '../../services/media.service';
import { ToastService } from '../../../../shared/services/toast.service';

/** Mirrors MediaServiceImpl.ALLOWED_EXTENSIONS - kept in sync manually since there's no metadata endpoint for it. */
const ALLOWED_EXTENSIONS = ['jpg', 'jpeg', 'png', 'webp', 'svg', 'pdf', 'docx', 'xlsx', 'mp4'];

@Component({
  selector: 'app-media-upload',
  templateUrl: './media-upload.component.html',
  styleUrls: ['./media-upload.component.scss'],
  standalone: false,
})
export class MediaUploadComponent {
  readonly allowedExtensions = ALLOWED_EXTENSIONS;
  readonly form: FormGroup;

  pendingFiles: File[] = [];
  submitting = false;
  errorMessage: string | null = null;
  dragActive = false;

  constructor(
    private readonly fb: FormBuilder,
    private readonly mediaService: MediaService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {
    this.form = this.fb.nonNullable.group({
      moduleType: ['GENERAL' as MediaModuleType, Validators.required],
      referenceId: [''],
    });
  }

  get moduleType() {
    return this.form.get('moduleType')!;
  }

  onFileInputChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.addFiles(input.files);
    input.value = '';
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.dragActive = true;
  }

  onDragLeave(): void {
    this.dragActive = false;
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.dragActive = false;
    this.addFiles(event.dataTransfer?.files ?? null);
  }

  removeFile(file: File): void {
    this.pendingFiles = this.pendingFiles.filter((f) => f !== file);
  }

  formatFileSize(bytes: number): string {
    if (bytes < 1024) {
      return `${bytes} B`;
    }
    const units = ['KB', 'MB', 'GB'];
    let value = bytes / 1024;
    let unitIndex = 0;
    while (value >= 1024 && unitIndex < units.length - 1) {
      value /= 1024;
      unitIndex++;
    }
    return `${value.toFixed(1)} ${units[unitIndex]}`;
  }

  onSubmit(): void {
    if (this.pendingFiles.length === 0) {
      this.errorMessage = 'Select at least one file to upload.';
      return;
    }

    this.submitting = true;
    this.errorMessage = null;

    const { moduleType, referenceId } = this.form.getRawValue();
    const trimmedReferenceId = referenceId.trim() || undefined;

    const upload$ =
      this.pendingFiles.length === 1
        ? this.mediaService.upload(this.pendingFiles[0], moduleType, trimmedReferenceId).pipe(map((media) => [media]))
        : this.mediaService.uploadMultiple(this.pendingFiles, moduleType, trimmedReferenceId);

    upload$.subscribe({
      next: (uploaded) => {
        this.submitting = false;
        this.toast.success(
          uploaded.length === 1
            ? `"${uploaded[0].originalFileName}" uploaded successfully.`
            : `${uploaded.length} files uploaded successfully.`,
        );
        this.router.navigate(uploaded.length === 1 ? ['/media', uploaded[0].id] : ['/media']);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to upload file(s). Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/media']);
  }

  private addFiles(fileList: FileList | null): void {
    if (!fileList) {
      return;
    }

    for (const file of Array.from(fileList)) {
      const extension = file.name.split('.').pop()?.toLowerCase() ?? '';
      if (!this.allowedExtensions.includes(extension)) {
        this.toast.error(`"${file.name}" was skipped - unsupported file type.`);
        continue;
      }
      this.pendingFiles = [...this.pendingFiles, file];
    }
  }
}
