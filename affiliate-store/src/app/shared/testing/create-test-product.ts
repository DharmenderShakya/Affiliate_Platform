import { Product } from '../models/product.model';

/** Test-only factory for a minimal valid Product — used by *.spec.ts files only, never imported by production code. */
export function createTestProduct(id: string, overrides: Partial<Product> = {}): Product {
  return {
    id,
    name: `Product ${id}`,
    slug: `product-${id}`,
    shortDescription: null,
    description: null,
    sku: null,
    price: 100,
    discountPrice: null,
    discountPercent: 0,
    affiliateUrl: 'https://example.com/buy',
    affiliateStoreName: null,
    imageUrl: null,
    categoryId: null,
    categoryName: null,
    brandId: null,
    brandName: null,
    rating: null,
    reviewCount: 0,
    displayOrder: 0,
    active: true,
    featured: false,
    bestSeller: false,
    trending: false,
    published: true,
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString(),
    ...overrides,
  };
}
