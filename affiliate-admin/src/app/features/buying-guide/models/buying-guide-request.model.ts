/** Payload for POST/PUT /buying-guides - mirrors the backend's BuyingGuideRequest record. */
export interface BuyingGuideRequest {
  title: string;
  slug?: string;
  excerpt?: string;
  content: string;
  featuredImageUrl?: string;
  categoryId?: string | null;
  tagIds?: string[];
  featured?: boolean;
}

/** Payload for POST /buying-guides/{id}/products and PUT .../products/{itemId}. */
export interface BuyingGuideProductRequest {
  productId: string;
  displayOrder?: number;
  recommendationLabel?: string;
  note?: string;
}

/** Payload for PUT /buying-guides/{id}/products/order - must be an exact permutation of current recommendation ids. */
export interface BuyingGuideProductRankingRequest {
  orderedItemIds: string[];
}

/** Payload for POST /buying-guides/{id}/sections and PUT .../sections/{sectionId}. */
export interface BuyingGuideSectionRequest {
  title: string;
  content: string;
  displayOrder?: number;
}

/** Payload for PATCH /buying-guides/{id}/schedule - scheduledPublishAt must be a future ISO instant. */
export interface BuyingGuideSchedulePublicationRequest {
  scheduledPublishAt: string;
}
