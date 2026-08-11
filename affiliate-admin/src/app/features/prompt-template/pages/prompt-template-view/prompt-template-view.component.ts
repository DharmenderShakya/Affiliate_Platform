import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { PromptTemplate } from '../../models/prompt-template.model';
import { PromptTemplateService } from '../../services/prompt-template.service';
import { ToastService } from '../../../../shared/services/toast.service';

type ViewTab = 'overview' | 'versions' | 'preview';

@Component({
  selector: 'app-prompt-template-view',
  templateUrl: './prompt-template-view.component.html',
  styleUrls: ['./prompt-template-view.component.scss'],
  standalone: false,
})
export class PromptTemplateViewComponent implements OnInit {
  template: PromptTemplate | null = null;
  loading = true;
  errorMessage: string | null = null;
  activeTab: ViewTab = 'overview';
  toggling = false;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly promptTemplateService: PromptTemplateService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.load();
  }

  onSelectTab(tab: ViewTab): void {
    this.activeTab = tab;
  }

  onEdit(): void {
    if (this.template) {
      this.router.navigate(['/prompt-templates', this.template.id, 'edit']);
    }
  }

  onBack(): void {
    this.router.navigate(['/prompt-templates']);
  }

  onToggleActive(): void {
    if (!this.template) {
      return;
    }
    this.toggling = true;
    const action$ = this.template.active
      ? this.promptTemplateService.deactivate(this.template.id)
      : this.promptTemplateService.activate(this.template.id);

    action$.subscribe({
      next: (updated) => {
        this.toggling = false;
        this.template = updated;
        this.toast.success(updated.active ? `"${updated.name}" activated.` : `"${updated.name}" deactivated.`);
      },
      error: (error) => {
        this.toggling = false;
        this.toast.error(error?.error?.message ?? 'Unable to update this template.');
      },
    });
  }

  onVersionCreated(): void {
    this.load();
  }

  private load(): void {
    const id = this.route.snapshot.paramMap.get('id')!;
    this.loading = true;

    this.promptTemplateService.getById(id).subscribe({
      next: (template) => {
        this.template = template;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load prompt template.';
      },
    });
  }
}
