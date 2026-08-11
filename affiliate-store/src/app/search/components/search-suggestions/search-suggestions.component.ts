import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { SEARCH_TYPE_ICONS, SEARCH_TYPE_LABELS } from '../../models/search-result-type.model';
import { SearchSuggestion } from '../../models/search-suggestion.model';

interface HighlightSegment {
  text: string;
  match: boolean;
}

/**
 * Presentational suggestion dropdown for GlobalSearchComponent. Kept
 * separate so the parent owns all state/keyboard-nav logic and this stays
 * a pure @Input/@Output renderer.
 */
@Component({
  selector: 'app-search-suggestions',
  templateUrl: './search-suggestions.component.html',
  styleUrl: './search-suggestions.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SearchSuggestionsComponent {
  @Input() suggestions: SearchSuggestion[] = [];
  @Input() recentSearches: string[] = [];
  @Input() loading = false;
  @Input() query = '';
  @Input() activeIndex = -1;

  @Output() suggestionSelected = new EventEmitter<SearchSuggestion>();
  @Output() recentSelected = new EventEmitter<string>();
  @Output() recentCleared = new EventEmitter<void>();

  readonly typeLabels = SEARCH_TYPE_LABELS;
  readonly typeIcons = SEARCH_TYPE_ICONS;

  trackById(_index: number, suggestion: SearchSuggestion): string {
    return suggestion.type + suggestion.id;
  }

  /** Splits `text` around the first case-insensitive match of the current query, for <mark> highlighting without innerHTML. */
  highlightSegments(text: string): HighlightSegment[] {
    const term = this.query.trim();
    if (!term) {
      return [{ text, match: false }];
    }

    const idx = text.toLowerCase().indexOf(term.toLowerCase());
    if (idx === -1) {
      return [{ text, match: false }];
    }

    const segments: HighlightSegment[] = [];
    if (idx > 0) {
      segments.push({ text: text.slice(0, idx), match: false });
    }
    segments.push({ text: text.slice(idx, idx + term.length), match: true });
    if (idx + term.length < text.length) {
      segments.push({ text: text.slice(idx + term.length), match: false });
    }
    return segments;
  }
}
