/** Mirrors affiliate-api's StoreCategorySummary. parentId supports building a Category / Sub-Category filter hierarchy. */
export interface StoreCategorySummary {
  id: string;
  name: string;
  slug: string;
  imageUrl: string | null;
  parentId: string | null;
  productCount: number;
}
