import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { PromptTemplate } from '../../models/prompt-template.model';
import { DEFAULT_PROMPT_TEMPLATE_FILTER, PromptTemplateFilter } from '../../models/prompt-template-filter.model';
import { PromptTemplateService } from '../../services/prompt-template.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-prompt-template-list',
  templateUrl: './prompt-template-list.component.html',
  styleUrls: ['./prompt-template-list.component.scss'],
  standalone: false,
})
export class PromptTemplateListComponent implements OnInit {
  allTemplates: PromptTemplate[] = [];
  templates: PromptTemplate[] = [];
  loading = true;
  errorMessage: string | null = null;

  filter: PromptTemplateFilter = { ...DEFAULT_PROMPT_TEMPLATE_FILTER };
  togglingId: string | null = null;

  deleteTarget: PromptTemplate | null = null;
  deleteBusy = false;

  constructor(
    private readonly promptTemplateService: PromptTemplateService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.load();
  }

  onFilterChange(filter: PromptTemplateFilter): void {
    this.filter = filter;
    this.load();
  }

  onAddNew(): void {
    this.router.navigate(['/prompt-templates/add']);
  }

  onView(template: PromptTemplate): void {
    this.router.navigate(['/prompt-templates', template.id]);
  }

  onEdit(template: PromptTemplate): void {
    this.router.navigate(['/prompt-templates', template.id, 'edit']);
  }

  onActiveToggle(template: PromptTemplate): void {
    this.togglingId = template.id;
    const action$ = template.active ? this.promptTemplateService.deactivate(template.id) : this.promptTemplateService.activate(template.id);

    action$.subscribe({
      next: (updated) => {
        this.togglingId = null;
        this.toast.success(updated.active ? `"${updated.name}" activated.` : `"${updated.name}" deactivated.`);
        this.load();
      },
      error: (error) => {
        this.togglingId = null;
        this.toast.error(error?.error?.message ?? 'Unable to update this template.');
      },
    });
  }

  onDeleteRequest(template: PromptTemplate): void {
    this.deleteTarget = template;
  }

  onDeleteCancel(): void {
    this.deleteTarget = null;
  }

  onDeleteConfirm(): void {
    if (!this.deleteTarget) {
      return;
    }
    const target = this.deleteTarget;
    this.deleteBusy = true;

    this.promptTemplateService.delete(target.id).subscribe({
      next: () => {
        this.deleteBusy = false;
        this.deleteTarget = null;
        this.toast.success(`Template "${target.name}" deleted.`);
        this.load();
      },
      error: (error) => {
        this.deleteBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to delete this template.');
      },
    });
  }

  private load(): void {
    this.loading = true;
    this.errorMessage = null;

    const contentType = this.filter.contentType !== 'all' ? this.filter.contentType : undefined;

    this.promptTemplateService.getAll(contentType).subscribe({
      next: (templates) => {
        this.allTemplates = templates;
        this.applyClientFilter();
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load prompt templates.';
      },
    });
  }

  /** Only contentType is a server-side filter; keyword/active are applied client-side on top of it. */
  private applyClientFilter(): void {
    const keyword = this.filter.keyword.trim().toLowerCase();
    this.templates = this.allTemplates.filter((template) => {
      const matchesKeyword = !keyword || template.name.toLowerCase().includes(keyword);
      const matchesActive =
        this.filter.active === 'all' || (this.filter.active === 'active' ? template.active : !template.active);
      return matchesKeyword && matchesActive;
    });
  }
}
