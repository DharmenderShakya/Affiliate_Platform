import { CategoryPageSectionView } from './category-page-section.model';

/** Mirrors affiliate-api's CategoryPageResponse - the whole dynamically-composed category page. */
export interface CategoryPage {
  categoryId: string;
  categoryName: string;
  categorySlug: string;
  categoryDescription: string | null;
  categoryImageUrl: string | null;
  sections: CategoryPageSectionView[];
}
