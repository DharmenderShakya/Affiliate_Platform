import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { BuyingGuide, BuyingGuideSection } from '../../models/buying-guide.model';
import { BuyingGuideSectionRequest } from '../../models/buying-guide-request.model';
import { BuyingGuideService } from '../../services/buying-guide.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-buying-guide-sections',
  templateUrl: './buying-guide-sections.component.html',
  styleUrls: ['./buying-guide-sections.component.scss'],
  standalone: false,
})
export class BuyingGuideSectionsComponent {
  @Input({ required: true }) guideId!: string;
  @Input() sections: BuyingGuideSection[] = [];
  @Output() readonly updated = new EventEmitter<BuyingGuide>();

  addFormVisible = false;
  editingSectionId: string | null = null;
  busy = false;

  private dragIndex: number | null = null;

  readonly form: FormGroup;

  constructor(
    private readonly fb: FormBuilder,
    private readonly buyingGuideService: BuyingGuideService,
    private readonly toast: ToastService,
  ) {
    this.form = this.fb.nonNullable.group({
      title: ['', [Validators.required, Validators.maxLength(250)]],
      content: ['', [Validators.required]],
      displayOrder: [0, [Validators.required, Validators.min(0)]],
    });
  }

  get sortedSections(): BuyingGuideSection[] {
    return [...this.sections].sort((a, b) => a.displayOrder - b.displayOrder);
  }

  onOpenAddForm(): void {
    this.addFormVisible = true;
    this.editingSectionId = null;
    this.form.reset({ title: '', content: '', displayOrder: this.sections.length });
  }

  onEdit(section: BuyingGuideSection): void {
    this.editingSectionId = section.id;
    this.addFormVisible = false;
    this.form.reset({ title: section.title, content: section.content, displayOrder: section.displayOrder });
  }

  onCancel(): void {
    this.addFormVisible = false;
    this.editingSectionId = null;
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const request = { title: value.title.trim(), content: value.content, displayOrder: value.displayOrder };
    const isEdit = !!this.editingSectionId;
    this.busy = true;

    const save$ = this.editingSectionId
      ? this.buyingGuideService.updateSection(this.guideId, this.editingSectionId, request)
      : this.buyingGuideService.addSection(this.guideId, request);

    save$.subscribe({
      next: (guide) => {
        this.busy = false;
        this.addFormVisible = false;
        this.editingSectionId = null;
        this.updated.emit(guide);
        this.toast.success(isEdit ? 'Section updated.' : 'Section added.');
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to save section.');
      },
    });
  }

  onRemove(section: BuyingGuideSection): void {
    this.busy = true;
    this.buyingGuideService.removeSection(this.guideId, section.id).subscribe({
      next: (guide) => {
        this.busy = false;
        this.updated.emit(guide);
        this.toast.success(`Section "${section.title}" removed.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to remove section.');
      },
    });
  }

  onDragStart(index: number): void {
    this.dragIndex = index;
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
  }

  onDrop(dropIndex: number): void {
    if (this.dragIndex === null || this.dragIndex === dropIndex || this.busy) {
      this.dragIndex = null;
      return;
    }

    const reordered = this.sortedSections;
    const [moved] = reordered.splice(this.dragIndex, 1);
    reordered.splice(dropIndex, 0, moved);
    this.dragIndex = null;

    /** No bulk reorder endpoint for sections (unlike products) - re-persist every displayOrder individually. */
    this.busy = true;
    const calls = reordered.map((section, index) => {
      const request: BuyingGuideSectionRequest = { title: section.title, content: section.content, displayOrder: index };
      return this.buyingGuideService.updateSection(this.guideId, section.id, request);
    });

    forkJoin(calls).subscribe({
      next: (results) => {
        this.busy = false;
        this.updated.emit(results[results.length - 1]);
        this.toast.success('Sections reordered.');
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to reorder sections.');
      },
    });
  }
}
