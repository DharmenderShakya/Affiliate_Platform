import { Component, OnInit } from '@angular/core';
import { AiProvider, AiProviderHealthCheck } from '../../models/ai-provider.model';
import { AiService } from '../../services/ai.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-ai-providers',
  templateUrl: './ai-providers.component.html',
  styleUrls: ['./ai-providers.component.scss'],
  standalone: false,
})
export class AiProvidersComponent implements OnInit {
  providers: AiProvider[] = [];
  loading = true;
  errorMessage: string | null = null;

  health: Record<string, AiProviderHealthCheck> = {};
  checkingId: string | null = null;
  checkingAll = false;

  constructor(
    private readonly aiService: AiService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.load();
  }

  onCheckHealth(provider: AiProvider): void {
    this.checkingId = provider.id;
    this.aiService.checkProviderHealth(provider.id).subscribe({
      next: (result) => {
        this.checkingId = null;
        this.health = { ...this.health, [provider.id]: result };
      },
      error: (error) => {
        this.checkingId = null;
        this.toast.error(error?.error?.message ?? 'Unable to check provider health.');
      },
    });
  }

  onCheckAll(): void {
    this.checkingAll = true;
    this.aiService.checkAllProvidersHealth().subscribe({
      next: (results) => {
        this.checkingAll = false;
        const next: Record<string, AiProviderHealthCheck> = { ...this.health };
        for (const result of results) {
          next[result.providerId] = result;
        }
        this.health = next;
        this.toast.success('Health check completed for every active provider.');
      },
      error: (error) => {
        this.checkingAll = false;
        this.toast.error(error?.error?.message ?? 'Unable to check provider health.');
      },
    });
  }

  private load(): void {
    this.loading = true;
    this.aiService.getProviders().subscribe({
      next: (providers) => {
        this.providers = providers;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load AI providers.';
      },
    });
  }
}
