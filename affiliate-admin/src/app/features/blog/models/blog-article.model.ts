export type BlogArticleStatus = 'DRAFT' | 'IN_REVIEW' | 'SCHEDULED' | 'PUBLISHED';

export interface BlogTag {
  id: string;
  name: string;
  slug: string;
}

/** Domain model used throughout the Blog feature's components/pages. */
export interface BlogArticle {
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
  tags: BlogTag[];
  status: BlogArticleStatus;
  publishedAt: string | null;
  scheduledPublishAt: string | null;
  featured: boolean;
  aiGenerated: boolean;
  viewCount: number;
  readingTimeMinutes: number;
  createdAt: string;
  updatedAt: string;
}
