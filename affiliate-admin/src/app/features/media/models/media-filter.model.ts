import { MediaModuleType, MediaType } from './media.model';

export type MediaActiveFilter = 'all' | 'active' | 'inactive';
export type MediaTrashFilter = 'all' | 'not-deleted' | 'trash';

/** Filter criteria sent as query params to GET /media/search (server-side, like Product/Blog). */
export interface MediaFilter {
  keyword: string;
  moduleType: MediaModuleType | 'all';
  mediaType: MediaType | 'all';
  active: MediaActiveFilter;
  deleted: MediaTrashFilter;
  referenceId: string;
}

export const DEFAULT_MEDIA_FILTER: MediaFilter = {
  keyword: '',
  moduleType: 'all',
  mediaType: 'all',
  active: 'all',
  deleted: 'not-deleted',
  referenceId: '',
};
