import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

@Component({
  selector: 'app-media-rename-modal',
  templateUrl: './media-rename-modal.component.html',
  styleUrls: ['./media-rename-modal.component.scss'],
  standalone: false,
})
export class MediaRenameModalComponent implements OnChanges {
  @Input() visible = false;
  @Input() currentName = '';
  @Input() busy = false;
  @Output() readonly confirmed = new EventEmitter<string>();
  @Output() readonly cancelled = new EventEmitter<void>();

  readonly form: FormGroup;

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.nonNullable.group({
      name: ['', [Validators.required, Validators.maxLength(255)]],
    });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['visible'] && this.visible) {
      this.form.reset({ name: this.currentName });
    }
  }

  get name() {
    return this.form.get('name')!;
  }

  onConfirm(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    if (!this.busy) {
      this.confirmed.emit(this.form.getRawValue().name.trim());
    }
  }

  onCancel(): void {
    if (!this.busy) {
      this.cancelled.emit();
    }
  }
}
