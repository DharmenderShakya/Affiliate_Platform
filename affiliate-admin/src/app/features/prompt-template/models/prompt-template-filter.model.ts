import { AiContentType } from './prompt-template.model';

/** Filter for GET /prompt-templates - the only supported filter is contentType (client-side keyword/active filtering is applied on top of the full list). */
export interface PromptTemplateFilter {
  contentType: AiContentType | 'all';
  keyword: string;
  active: 'all' | 'active' | 'inactive';
}

export const DEFAULT_PROMPT_TEMPLATE_FILTER: PromptTemplateFilter = {
  contentType: 'all',
  keyword: '',
  active: 'all',
};
