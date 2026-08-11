import { AiContentType } from './ai-generation-request.model';
import { AiContentTypeUsage, AiProviderUsage } from './ai-usage-statistics.model';

/** Token consumption report over an optional date range - shape of the backend's TokenUsageReportResponse. */
export interface TokenUsageReport {
  totalRequests: number;
  totalTokensUsed: number;
  averageTokensPerRequest: number;
  byProvider: AiProviderUsage[];
  byContentType: AiContentTypeUsage[];
}

export interface TokenUsageReportFilter {
  startDate: string | null;
  endDate: string | null;
  providerId: string | 'all';
  contentType: AiContentType | 'all';
}

export const DEFAULT_TOKEN_USAGE_REPORT_FILTER: TokenUsageReportFilter = {
  startDate: null,
  endDate: null,
  providerId: 'all',
  contentType: 'all',
};
