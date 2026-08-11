import { AiContentType } from './ai-generation-request.model';

export interface AiContentTypeUsage {
  contentType: AiContentType;
  requestCount: number;
}

export interface AiProviderUsage {
  providerId: string;
  providerName: string;
  requestCount: number;
  tokensUsed: number;
}

/** Overall AI usage snapshot - shape of the backend's AiUsageStatisticsResponse. */
export interface AiUsageStatistics {
  totalRequests: number;
  completedRequests: number;
  failedRequests: number;
  pendingRequests: number;
  processingRequests: number;
  totalTokensUsed: number;
  successRatePercent: number;
  requestsByContentType: AiContentTypeUsage[];
  requestsByProvider: AiProviderUsage[];
}
