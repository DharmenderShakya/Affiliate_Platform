import { Component } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

type SubmitState = 'idle' | 'success' | 'error';

@Component({
  selector: 'app-newsletter',
  templateUrl: './newsletter.component.html',
  styleUrl: './newsletter.component.scss',
  standalone: false,
})
export class NewsletterComponent {
  readonly form = new FormGroup({
    email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email] }),
  });

  state: SubmitState = 'idle';

  get emailControl() {
    return this.form.controls.email;
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.state = 'error';
      return;
    }

    // No newsletter backend exists yet — this confirms the submission was
    // captured client-side; wiring it to a real subscription endpoint is a
    // future phase.
    this.state = 'success';
    this.form.reset();
  }
}
