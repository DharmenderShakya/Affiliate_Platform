/** Payload shape for POST/PUT /categories - mirrors the backend's CategoryRequest record. */
export interface CategoryRequest {
  name: string;
  slug?: string;
  description?: string;
  imageUrl?: string;
  parentId?: string | null;
  displayOrder?: number;
  active?: boolean;
}
