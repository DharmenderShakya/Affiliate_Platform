/** Payload shape for POST/PUT /blog-articles - mirrors the backend's BlogArticleRequest record. */
export interface BlogArticleRequest {
  title: string;
  slug?: string;
  excerpt?: string;
  content: string;
  featuredImageUrl?: string;
  categoryId?: string | null;
  tagIds?: string[];
  featured?: boolean;
}
