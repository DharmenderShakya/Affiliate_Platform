/**
 * Mirrors the JSON shape of a Spring Data `Page<T>` response (e.g. the
 * paginated list endpoints used by modules such as Product/Blog/Media).
 * The Category endpoints return a plain array rather than a page, so this
 * isn't used by the Category module yet - it's here so future modules that
 * do paginate server-side don't each redefine the same shape.
 */
export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
  numberOfElements: number;
  empty: boolean;
}
