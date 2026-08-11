import { AiContentType, AiGenerationStatus } from './ai-generation-request.model';

export interface AiHistoryFilter {
  status: AiGenerationStatus | 'all';
  contentType: AiContentType | 'all';
  providerId: string | 'all';
  startDate: string | null;
  endDate: string | null;
}

export const DEFAULT_AI_HISTORY_FILTER: AiHistoryFilter = {
  status: 'all',
  contentType: 'all',
  providerId: 'all',
  startDate: null,
  endDate: null,
};
