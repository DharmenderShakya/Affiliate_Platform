import { Component } from '@angular/core';
import { FormBuilder, Validators, FormGroup } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss'],
  standalone:false
})
export class LoginComponent {

  submitting = false;
  errorMessage: string | null = null;

  readonly form: FormGroup;

  constructor(
    private readonly fb: FormBuilder,
    private readonly authService: AuthService,
    private readonly router: Router,
    private readonly route: ActivatedRoute
  ) {
    this.form = this.fb.nonNullable.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
  }
get email() {
  return this.form.get('email')!;
}

get password() {
  return this.form.get('password')!;
}

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting = true;
    this.errorMessage = null;

    this.authService.login(this.form.getRawValue()).subscribe({
      next: () => {
        this.submitting = false;

        const returnUrl =
          this.route.snapshot.queryParamMap.get('returnUrl') ?? '/dashboard';

        this.router.navigateByUrl(returnUrl);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage =
          error?.error?.message ?? 'Unable to sign in. Please try again.';
      }
    });
  }
}