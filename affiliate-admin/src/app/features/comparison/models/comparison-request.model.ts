/** Payload for POST/PUT/draft /comparisons - mirrors the backend's ComparisonRequest record. */
export interface ComparisonRequest {
  title: string;
  slug?: string;
  excerpt?: string;
  content: string;
  featuredImageUrl?: string;
  categoryId?: string | null;
  tagIds?: string[];
  featured?: boolean;
}

/** Payload for POST /comparisons/{id}/products and PUT .../products/{itemId}. */
export interface ComparisonProductRequest {
  productId: string;
  displayOrder?: number;
  highlightLabel?: string;
  note?: string;
}

/** Payload for PATCH /comparisons/{id}/schedule - scheduledPublishAt must be a future ISO instant. */
export interface ComparisonSchedulePublicationRequest {
  scheduledPublishAt: string;
}
