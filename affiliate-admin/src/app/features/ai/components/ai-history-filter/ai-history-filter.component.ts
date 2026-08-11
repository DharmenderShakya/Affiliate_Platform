import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';
import { AI_CONTENT_TYPE_LABELS } from '../../models/ai-generation-request.model';
import { AiHistoryFilter, DEFAULT_AI_HISTORY_FILTER } from '../../models/ai-history-filter.model';
import { AiProvider } from '../../models/ai-provider.model';

@Component({
  selector: 'app-ai-history-filter',
  templateUrl: './ai-history-filter.component.html',
  styleUrls: ['./ai-history-filter.component.scss'],
  standalone: false,
})
export class AiHistoryFilterComponent implements OnInit, OnDestroy {
  @Input() providerOptions: AiProvider[] = [];
  @Output() readonly filterChange = new EventEmitter<AiHistoryFilter>();

  readonly form: FormGroup;
  readonly contentTypeOptions = Object.entries(AI_CONTENT_TYPE_LABELS).map(([value, label]) => ({ value, label }));

  private readonly destroy$ = new Subject<void>();

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.nonNullable.group({ ...DEFAULT_AI_HISTORY_FILTER });
  }

  ngOnInit(): void {
    this.form.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged((a, b) => JSON.stringify(a) === JSON.stringify(b)),
        takeUntil(this.destroy$),
      )
      .subscribe((value) => this.filterChange.emit(value as AiHistoryFilter));
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onClear(): void {
    this.form.reset({ ...DEFAULT_AI_HISTORY_FILTER });
  }
}
