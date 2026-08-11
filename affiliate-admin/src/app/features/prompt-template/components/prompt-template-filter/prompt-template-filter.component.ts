import { Component, EventEmitter, OnDestroy, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';
import { AI_CONTENT_TYPE_LABELS } from '../../models/prompt-template.model';
import { DEFAULT_PROMPT_TEMPLATE_FILTER, PromptTemplateFilter } from '../../models/prompt-template-filter.model';

@Component({
  selector: 'app-prompt-template-filter',
  templateUrl: './prompt-template-filter.component.html',
  styleUrls: ['./prompt-template-filter.component.scss'],
  standalone: false,
})
export class PromptTemplateFilterComponent implements OnInit, OnDestroy {
  @Output() readonly filterChange = new EventEmitter<PromptTemplateFilter>();

  readonly form: FormGroup;
  readonly contentTypeOptions = Object.entries(AI_CONTENT_TYPE_LABELS).map(([value, label]) => ({ value, label }));
  private readonly destroy$ = new Subject<void>();

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.nonNullable.group({ ...DEFAULT_PROMPT_TEMPLATE_FILTER });
  }

  ngOnInit(): void {
    this.form.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged((a, b) => JSON.stringify(a) === JSON.stringify(b)),
        takeUntil(this.destroy$),
      )
      .subscribe((value) => this.filterChange.emit(value as PromptTemplateFilter));
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onClear(): void {
    this.form.reset({ ...DEFAULT_PROMPT_TEMPLATE_FILTER });
  }
}
