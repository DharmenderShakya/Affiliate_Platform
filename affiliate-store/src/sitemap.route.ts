import type { Express } from 'express';
import { buildSitemapIndex, buildUrlSet, chunkArray, SitemapUrl } from './app/core/seo/sitemap.builder';
import { BlogCategorySummary } from './app/pages/blog/models/blog-category-summary.model';
import { BlogTagSummary } from './app/pages/blog/models/blog-tag-summary.model';
import { StoreBlogSummary } from './app/pages/blog/models/store-blog-summary.model';
import { StoreBuyingGuideSummary } from './app/pages/buying-guide/models/store-buying-guide-summary.model';
import { StoreComparisonSummary } from './app/pages/comparison/models/store-comparison-summary.model';
import { PagedResponse } from './app/shared/models/paged-response.model';
import { Product } from './app/shared/models/product.model';
import { StoreBrandSummary } from './app/shared/models/store-brand-summary.model';
import { StoreCategorySummary } from './app/shared/models/store-category-summary.model';
import { environment } from './environments/environment';

/** One sitemap.xml file (~50k URL spec limit) worth of entries — kept well under that so a browser/crawler never chokes on one response. */
const MAX_URLS_PER_SITEMAP = 45000;
/** Defensive cap on paginated fetches — real catalogs are nowhere near this; it only exists so a misbehaving API can't loop forever. */
const MAX_PAGES = 500;
const PAGE_SIZE = 100;

async function fetchJson<T>(path: string): Promise<T | null> {
  try {
    const response = await fetch(`${environment.apiBaseUrl}/${path}`);
    if (!response.ok) {
      return null;
    }
    return (await response.json()) as T;
  } catch {
    return null;
  }
}

/** Walks every page of a Spring Data Page<T> endpoint, collecting `.content` until `last: true` (or MAX_PAGES, whichever comes first). */
async function fetchAllPages<T>(path: string): Promise<T[]> {
  const results: T[] = [];
  for (let page = 0; page < MAX_PAGES; page++) {
    const separator = path.includes('?') ? '&' : '?';
    const data = await fetchJson<PagedResponse<T>>(`${path}${separator}page=${page}&size=${PAGE_SIZE}`);
    if (!data || data.content.length === 0) {
      break;
    }
    results.push(...data.content);
    if (data.last) {
      break;
    }
  }
  return results;
}

async function buildProductUrls(): Promise<SitemapUrl[]> {
  const products = await fetchAllPages<Product>('store/products');
  return products.map((product) => ({ loc: `${environment.siteUrl}/product/${product.slug}`, lastmod: product.updatedAt }));
}

async function buildCategoryUrls(): Promise<SitemapUrl[]> {
  const categories = (await fetchJson<StoreCategorySummary[]>('store/categories')) ?? [];
  return categories.map((category) => ({ loc: `${environment.siteUrl}/category/${category.slug}` }));
}

async function buildBrandUrls(): Promise<SitemapUrl[]> {
  const brands = (await fetchJson<StoreBrandSummary[]>('store/brands')) ?? [];
  return brands.map((brand) => ({ loc: `${environment.siteUrl}/brand/${brand.slug}` }));
}

async function buildBlogUrls(): Promise<SitemapUrl[]> {
  const blogs = await fetchAllPages<StoreBlogSummary>('store/blogs');
  return blogs.map((blog) => ({ loc: `${environment.siteUrl}/blog/${blog.slug}`, lastmod: blog.updatedAt }));
}

async function buildBlogCategoryUrls(): Promise<SitemapUrl[]> {
  const categories = (await fetchJson<BlogCategorySummary[]>('store/blogs/categories')) ?? [];
  return categories.map((category) => ({ loc: `${environment.siteUrl}/blog/category/${category.categorySlug}` }));
}

async function buildBlogTagUrls(): Promise<SitemapUrl[]> {
  const tags = (await fetchJson<BlogTagSummary[]>('store/blogs/tags')) ?? [];
  return tags.map((tag) => ({ loc: `${environment.siteUrl}/blog/tag/${tag.tagSlug}` }));
}

async function buildBuyingGuideUrls(): Promise<SitemapUrl[]> {
  const guides = await fetchAllPages<StoreBuyingGuideSummary>('store/buying-guides');
  return guides.map((guide) => ({ loc: `${environment.siteUrl}/buying-guide/${guide.slug}`, lastmod: guide.updatedAt }));
}

async function buildComparisonUrls(): Promise<SitemapUrl[]> {
  const comparisons = await fetchAllPages<StoreComparisonSummary>('store/comparisons');
  return comparisons.map((comparison) => ({
    loc: `${environment.siteUrl}/comparison/${comparison.slug}`,
    lastmod: comparison.updatedAt,
  }));
}

async function buildStaticUrls(): Promise<SitemapUrl[]> {
  return [
    { loc: environment.siteUrl },
    { loc: `${environment.siteUrl}/products` },
    { loc: `${environment.siteUrl}/brands` },
    { loc: `${environment.siteUrl}/blog` },
    { loc: `${environment.siteUrl}/buying-guides` },
    { loc: `${environment.siteUrl}/comparisons` },
  ];
}

/**
 * One builder per indexable content type — each hits only the existing
 * public /store/** endpoints (see StoreProductController etc. in
 * affiliate-service), never a mock. Never includes /search, /wishlist,
 * /compare, /recently-viewed (see robots.route.ts's DISALLOWED_PATHS).
 */
const SITEMAP_BUILDERS: Record<string, () => Promise<SitemapUrl[]>> = {
  static: buildStaticUrls,
  products: buildProductUrls,
  categories: buildCategoryUrls,
  brands: buildBrandUrls,
  blogs: buildBlogUrls,
  'blog-categories': buildBlogCategoryUrls,
  'blog-tags': buildBlogTagUrls,
  'buying-guides': buildBuyingGuideUrls,
  comparisons: buildComparisonUrls,
};

/** Parses "products" -> {type:"products", chunk:0} and "products-2" -> {type:"products", chunk:1} — the numbered-suffix scheme the index below emits once a type's URL count exceeds MAX_URLS_PER_SITEMAP. */
function parseSitemapParam(raw: string): { type: string; chunk: number } {
  const match = /^(.+?)(?:-(\d+))$/.exec(raw);
  if (!match || !SITEMAP_BUILDERS[match[1]]) {
    return { type: raw, chunk: 0 };
  }
  return { type: match[1], chunk: Number(match[2]) - 1 };
}

export function registerSitemapRoutes(app: Express): void {
  app.get('/sitemap.xml', async (_req, res) => {
    try {
      const sitemaps: SitemapUrl[] = [];
      for (const [type, builder] of Object.entries(SITEMAP_BUILDERS)) {
        const urls = await builder();
        const chunks = chunkArray(urls, MAX_URLS_PER_SITEMAP);
        chunks.forEach((_, index) => {
          const suffix = chunks.length > 1 ? `-${index + 1}` : '';
          sitemaps.push({ loc: `${environment.siteUrl}/sitemap-${type}${suffix}.xml` });
        });
      }
      res.type('application/xml').send(buildSitemapIndex(sitemaps));
    } catch {
      res.status(500).type('application/xml').send(buildSitemapIndex([]));
    }
  });

  app.get('/sitemap-:type.xml', async (req, res) => {
    const { type, chunk } = parseSitemapParam(req.params['type']);
    const builder = SITEMAP_BUILDERS[type];
    if (!builder) {
      res.status(404).type('application/xml').send(buildUrlSet([]));
      return;
    }
    try {
      const urls = await builder();
      const chunks = chunkArray(urls, MAX_URLS_PER_SITEMAP);
      res.type('application/xml').send(buildUrlSet(chunks[chunk] ?? []));
    } catch {
      res.status(500).type('application/xml').send(buildUrlSet([]));
    }
  });
}
