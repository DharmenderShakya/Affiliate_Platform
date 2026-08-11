export type MediaSortField = 'originalFileName' | 'fileSize' | 'uploadedAt' | 'createdAt';
export type SortDirection = 'asc' | 'desc';

export interface MediaSort {
  field: MediaSortField;
  direction: SortDirection;
}

export const DEFAULT_MEDIA_SORT: MediaSort = {
  field: 'createdAt',
  direction: 'desc',
};
