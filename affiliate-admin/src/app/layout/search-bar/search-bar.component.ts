import { Component } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';

@Component({
  selector: 'app-search-bar',
  templateUrl: './search-bar.component.html',
  styleUrl: './search-bar.component.scss',
  standalone: false,
})
export class SearchBarComponent {
  readonly searchForm = new FormGroup({
    query: new FormControl('', { nonNullable: true, validators: [Validators.maxLength(120)] }),
  });

  constructor(private readonly router: Router) {}

  onSubmit(): void {
    const query = this.searchForm.controls.query.value.trim();
    if (!query) {
      return;
    }

    this.router.navigate(['/search'], { queryParams: { search: query } });
  }
}
