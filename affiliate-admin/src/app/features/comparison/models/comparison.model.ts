export type ComparisonStatus = 'DRAFT' | 'IN_REVIEW' | 'SCHEDULED' | 'PUBLISHED';

export interface ComparisonTag {
  id: string;
  name: string;
  slug: string;
}

/** One product included in the comparison, with its own display order and optional highlight/note. */
export interface ComparisonProduct {
  id: string;
  productId: string;
  productName: string;
  productSlug: string;
  productImageUrl: string | null;
  productPrice: number;
  displayOrder: number;
  highlightLabel: string | null;
  note: string | null;
}

/** One value cell in the comparison table, tied to a single compared product entry. */
export interface ComparisonAttributeValue {
  id: string;
  comparisonProductId: string;
  value: string;
}

/**
 * One row of the comparison table (e.g. "RAM", "Battery Life"). Built by the backend from each
 * compared product's specifications/attributes via POST /comparisons/{id}/generate-table - there
 * is no manual add/edit/delete endpoint for individual rows.
 */
export interface ComparisonAttribute {
  id: string;
  comparisonId: string;
  name: string;
  displayOrder: number;
  values: ComparisonAttributeValue[];
}

/** Domain model used throughout the Comparison feature's components/pages. */
export interface Comparison {
  id: string;
  title: string;
  slug: string;
  excerpt: string | null;
  content: string;
  featuredImageUrl: string | null;
  categoryId: string | null;
  categoryName: string | null;
  authorId: string | null;
  authorName: string | null;
  tags: ComparisonTag[];
  products: ComparisonProduct[];
  attributes: ComparisonAttribute[];
  winnerProductId: string | null;
  winnerProductName: string | null;
  status: ComparisonStatus;
  publishedAt: string | null;
  scheduledPublishAt: string | null;
  featured: boolean;
  aiGenerated: boolean;
  viewCount: number;
  readingTimeMinutes: number;
  createdAt: string;
  updatedAt: string;
}
