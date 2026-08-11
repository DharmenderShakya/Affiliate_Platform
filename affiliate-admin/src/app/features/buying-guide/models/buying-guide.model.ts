export type BuyingGuideStatus = 'DRAFT' | 'IN_REVIEW' | 'SCHEDULED' | 'PUBLISHED';

export interface BuyingGuideTag {
  id: string;
  name: string;
  slug: string;
}

export interface BuyingGuideProduct {
  id: string;
  productId: string;
  productName: string;
  productSlug: string;
  productImageUrl: string | null;
  displayOrder: number;
  recommendationLabel: string | null;
  note: string | null;
}

export interface BuyingGuideSection {
  id: string;
  buyingGuideId: string;
  title: string;
  content: string;
  displayOrder: number;
}

/** Domain model used throughout the Buying Guide feature's components/pages. */
export interface BuyingGuide {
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
  tags: BuyingGuideTag[];
  products: BuyingGuideProduct[];
  sections: BuyingGuideSection[];
  status: BuyingGuideStatus;
  publishedAt: string | null;
  scheduledPublishAt: string | null;
  featured: boolean;
  aiGenerated: boolean;
  viewCount: number;
  readingTimeMinutes: number;
  createdAt: string;
  updatedAt: string;
}
