import { TestBed } from '@angular/core/testing';
import { createTestProduct } from '../../shared/testing/create-test-product';
import { StructuredDataService } from './structured-data.service';

describe('StructuredDataService', () => {
  let service: StructuredDataService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(StructuredDataService);
  });

  it('buildOrganization() and buildWebSite() describe the real configured site, not fabricated data', () => {
    const org = service.buildOrganization() as { '@type': string; name: string; url: string };
    expect(org['@type']).toBe('Organization');
    expect(org.url).toMatch(/^https?:\/\//);

    const site = service.buildWebSite() as { '@type': string; potentialAction: { target: string } };
    expect(site['@type']).toBe('WebSite');
    // The SearchAction must point at the actual working /search route (see Phase 10), not an invented endpoint.
    expect(site.potentialAction.target).toContain('/search?q=');
  });

  it('buildBreadcrumbList() builds one ListItem per entry with 1-based position', () => {
    const result = service.buildBreadcrumbList([{ label: 'Home', url: '/' }, { label: 'Products', url: '/products' }, { label: 'Widget' }]) as {
      itemListElement: { position: number; name: string; item?: string }[];
    };
    expect(result.itemListElement.length).toBe(3);
    expect(result.itemListElement[0].position).toBe(1);
    expect(result.itemListElement[2].item).toBeUndefined();
  });

  it('buildProduct() never fabricates rating/review data when the product has none', () => {
    const product = createTestProduct('1', { rating: null, reviewCount: 0 });
    const result = service.buildProduct(product, 'https://example.com/product/product-1') as { aggregateRating?: unknown };
    expect(result.aggregateRating).toBeUndefined();
  });

  it('buildProduct() includes aggregateRating only when real rating data exists', () => {
    const product = createTestProduct('1', { rating: 4.5, reviewCount: 12 });
    const result = service.buildProduct(product, 'https://example.com/product/product-1') as {
      aggregateRating?: { '@type': string; ratingValue: number; reviewCount: number };
    };
    expect(result.aggregateRating).toEqual({ '@type': 'AggregateRating', ratingValue: 4.5, reviewCount: 12 });
  });

  it('buildProduct() omits SKU/brand when the product has none, instead of inventing placeholder values', () => {
    const product = createTestProduct('1', { sku: null, brandName: null });
    const result = service.buildProduct(product, 'https://example.com/product/product-1') as { sku?: unknown; brand?: unknown };
    expect(result.sku).toBeUndefined();
    expect(result.brand).toBeUndefined();
  });

  it('buildArticle() only includes an author when one is provided', () => {
    const withAuthor = service.buildArticle({
      type: 'BlogPosting',
      headline: 'H',
      canonicalUrl: 'https://example.com/blog/h',
      authorName: 'Jane Doe',
    }) as { author?: { '@type': string; name: string } };
    expect(withAuthor.author).toEqual({ '@type': 'Person', name: 'Jane Doe' });

    const withoutAuthor = service.buildArticle({
      type: 'BlogPosting',
      headline: 'H',
      canonicalUrl: 'https://example.com/blog/h',
      authorName: null,
    }) as { author?: unknown };
    expect(withoutAuthor.author).toBeUndefined();
  });

  it('buildFaqPage() maps every FAQ to a Question/Answer pair', () => {
    const result = service.buildFaqPage([
      { id: '1', question: 'Q1', answer: 'A1', displayOrder: 0 },
      { id: '2', question: 'Q2', answer: 'A2', displayOrder: 1 },
    ]) as { mainEntity: { name: string; acceptedAnswer: { text: string } }[] };
    expect(result.mainEntity.length).toBe(2);
    expect(result.mainEntity[0].name).toBe('Q1');
    expect(result.mainEntity[0].acceptedAnswer.text).toBe('A1');
  });

  it('buildProductItemList() honors pageOffset so multi-page listings keep correct absolute positions', () => {
    const products = [createTestProduct('1'), createTestProduct('2')];
    const result = service.buildProductItemList(products, 20) as { itemListElement: { position: number }[] };
    expect(result.itemListElement.map((item) => item.position)).toEqual([21, 22]);
  });

  it('buildContentItemList() links to the given route prefix', () => {
    const result = service.buildContentItemList([{ title: 'Post', slug: 'post-1' }], '/blog') as {
      itemListElement: { url: string; name: string }[];
    };
    expect(result.itemListElement[0].url).toContain('/blog/post-1');
    expect(result.itemListElement[0].name).toBe('Post');
  });
});
