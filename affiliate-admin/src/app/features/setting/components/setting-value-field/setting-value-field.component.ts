import { Component, Input } from '@angular/core';
import { FormControl } from '@angular/forms';
import { SettingType } from '../../models/setting.model';

/**
 * Renders the right input control for a setting's type. Every setting's stored value is a plain
 * string on the backend (a conventional EAV-style settings table) - so the bound control's value
 * is always kept as a string here too, including for BOOLEAN ("true"/"false").
 */
@Component({
  selector: 'app-setting-value-field',
  templateUrl: './setting-value-field.component.html',
  styleUrls: ['./setting-value-field.component.scss'],
  standalone: false,
})
export class SettingValueFieldComponent {
  @Input({ required: true }) control!: FormControl;
  @Input({ required: true }) type!: SettingType;
  @Input() inputId = 'setting-value';
  @Input() placeholder: string | null = null;

  onBooleanChange(checked: boolean): void {
    this.control.setValue(checked ? 'true' : 'false');
  }
}
