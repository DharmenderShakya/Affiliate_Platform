/** Domain model used throughout the Category feature's components/pages. */
export interface Category {
  id: string;
  name: string;
  slug: string;
  description: string | null;
  imageUrl: string | null;
  parentId: string | null;
  parentName: string | null;
  displayOrder: number;
  active: boolean;
  createdAt: string;
  updatedAt: string;
  children: Category[];
}
