import { SearchResultType } from './search-result-type.model';

/** One row in the auto-suggestion dropdown. routerLink is fully resolved so the template never branches on `type`. */
export interface SearchSuggestion {
  type: SearchResultType;
  id: string;
  title: string;
  subtitle?: string | null;
  imageUrl?: string | null;
  routerLink: string[];
}
