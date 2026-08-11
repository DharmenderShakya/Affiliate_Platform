import { Product } from '../../../shared/models/product.model';
import { ProsConsItem } from '../../../shared/models/pros-cons-item.model';
import { ProductAttribute } from './product-attribute.model';
import { ProductExpertReview } from './product-expert-review.model';
import { ProductImage } from './product-image.model';
import { ProductRatingBreakdown } from './product-rating-breakdown.model';
import { ProductSpecification } from './product-specification.model';

/** Mirrors affiliate-api's StoreProductDetailResponse — the payload for GET /store/products/{slug}. */
export interface StoreProductDetail {
  product: Product;
  gallery: ProductImage[];
  features: ProductAttribute[];
  specifications: ProductSpecification[];
  prosAndCons: ProsConsItem[];
  ratingBreakdown: ProductRatingBreakdown[];
  expertReview: ProductExpertReview | null;
}
