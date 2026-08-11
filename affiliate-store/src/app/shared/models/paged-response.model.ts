/**
 * Mirrors the subset of Spring Data's Page<T> JSON shape that the UI
 * actually consumes.
 */
export interface PagedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}
