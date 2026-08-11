import { Component, EventEmitter, OnDestroy, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';
import { SETTING_TYPE_OPTIONS } from '../../models/setting.model';
import { DEFAULT_SETTING_FILTER, SettingFilter } from '../../models/setting-filter.model';

@Component({
  selector: 'app-setting-filter',
  templateUrl: './setting-filter.component.html',
  styleUrls: ['./setting-filter.component.scss'],
  standalone: false,
})
export class SettingFilterComponent implements OnInit, OnDestroy {
  @Output() readonly filterChange = new EventEmitter<SettingFilter>();

  readonly form: FormGroup;
  readonly typeOptions = SETTING_TYPE_OPTIONS;
  private readonly destroy$ = new Subject<void>();

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.nonNullable.group({ ...DEFAULT_SETTING_FILTER });
  }

  ngOnInit(): void {
    this.form.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged((a, b) => JSON.stringify(a) === JSON.stringify(b)),
        takeUntil(this.destroy$),
      )
      .subscribe((value) => this.filterChange.emit(value as SettingFilter));
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onClear(): void {
    this.form.reset({ ...DEFAULT_SETTING_FILTER });
  }
}
