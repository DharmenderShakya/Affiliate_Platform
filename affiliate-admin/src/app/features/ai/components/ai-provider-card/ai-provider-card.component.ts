import { Component, EventEmitter, Input, Output } from '@angular/core';
import { AiProvider, AiProviderHealthCheck } from '../../models/ai-provider.model';

@Component({
  selector: 'app-ai-provider-card',
  templateUrl: './ai-provider-card.component.html',
  styleUrls: ['./ai-provider-card.component.scss'],
  standalone: false,
})
export class AiProviderCardComponent {
  @Input({ required: true }) provider!: AiProvider;
  @Input() health: AiProviderHealthCheck | null = null;
  @Input() checking = false;

  @Output() readonly checkRequested = new EventEmitter<AiProvider>();
}
