import { Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Brand } from '../../pages/brand/models/brand.model';
import { BreadcrumbItem } from '../../shared/models/breadcrumb-item.model';
import { FaqItem } from '../../shared/models/faq-item.model';
import { Product } from '../../shared/models/product.model';

/** Well-known JSON-LD script ids — used by every page's SeoService.setStructuredData() call and by SeoService.resetMetadata()'s cleanup. Reusing the same id per schema type is what prevents duplicate JSON-LD across navigations (setStructuredData replaces, never appends). */
export const STRUCTURED_DATA_IDS = {
  organization: 'organization-schema',
  website: 'website-schema',
  breadcrumb: 'breadcrumb-schema',
  product: 'product-schema',
  productList: 'product-list-schema',
  itemList: 'itemlist-schema',
  article: 'article-schema',
  faq: 'faq-schema',
  brand: 'brand-schema',
  category: 'category-schema',
} as const;

interface ArticleConfig {
  type: 'Article' | 'BlogPosting';
  headline: string;
  description?: string | null;
  image?: string | null;
  authorName?: string | null;
  publishedAt?: string | null;
  updatedAt?: string | null;
  canonicalUrl: string;
}

interface ReviewConfig {
  author: string;
  reviewBody?: string | null;
  rating?: number | null;
  datePublished?: string | null;
}

interface WebPageConfig {
  type?: 'WebPage' | 'CollectionPage';
  name: string;
  description?: string | null;
  url: string;
}

/**
 * Pure JSON-LD builders — no DOM access, nothing SSR-specific, fully
 * unit-testable as plain functions. SeoService.setStructuredData() is what
 * actually injects the result into <head>; this service only ever builds
 * the object, and only from real data the caller already has (every field
 * is sourced from an actual API response — nothing here invents a value).
 */
@Injectable({
  providedIn: 'root',
})
export class StructuredDataService {
  buildOrganization(): object {
    return {
      '@context': 'https://schema.org',
      '@type': 'Organization',
      name: environment.siteName,
      url: environment.siteUrl,
    };
  }

  /** Includes a real SearchAction — /search?q= is the actual working site search route (see Phase 10). */
  buildWebSite(): object {
    return {
      '@context': 'https://schema.org',
      '@type': 'WebSite',
      name: environment.siteName,
      url: environment.siteUrl,
      potentialAction: {
        '@type': 'SearchAction',
        target: `${environment.siteUrl}/search?q={search_term_string}`,
        'query-input': 'required name=search_term_string',
      },
    };
  }

  buildBreadcrumbList(items: BreadcrumbItem[]): object {
    return {
      '@context': 'https://schema.org',
      '@type': 'BreadcrumbList',
      itemListElement: items.map((item, index) => ({
        '@type': 'ListItem',
        position: index + 1,
        name: item.label,
        item: item.url ? `${environment.siteUrl}${item.url}` : undefined,
      })),
    };
  }

  buildProduct(product: Product, canonicalUrl: string): object {
    return {
      '@context': 'https://schema.org',
      '@type': 'Product',
      name: product.name,
      description: product.shortDescription ?? product.description ?? undefined,
      image: product.imageUrl ?? undefined,
      brand: product.brandName ? { '@type': 'Brand', name: product.brandName } : undefined,
      sku: product.sku ?? undefined,
      offers: {
        '@type': 'Offer',
        url: canonicalUrl,
        priceCurrency: 'USD',
        price: (product.discountPrice ?? product.price).toFixed(2),
        availability: product.active ? 'https://schema.org/InStock' : 'https://schema.org/OutOfStock',
      },
      aggregateRating:
        product.rating != null && product.reviewCount > 0 ? this.buildAggregateRating(product.rating, product.reviewCount) : undefined,
    };
  }

  /** A page of products (e.g. /products, a category grid) — lighter per-item shape than buildFeaturedProductItemList. pageOffset lets multi-page listings keep correct absolute `position` values. */
  buildProductItemList(products: Product[], pageOffset = 0): object {
    return {
      '@context': 'https://schema.org',
      '@type': 'ItemList',
      itemListElement: products.map((product, index) => ({
        '@type': 'ListItem',
        position: pageOffset + index + 1,
        url: `${environment.siteUrl}/product/${product.slug}`,
        item: {
          '@type': 'Product',
          name: product.name,
          image: product.imageUrl ?? undefined,
          offers: {
            '@type': 'Offer',
            price: (product.discountPrice ?? product.price).toFixed(2),
            priceCurrency: 'USD',
          },
        },
      })),
    };
  }

  /** A curated set of products (a buying guide's recommendations, a comparison's compared products) — richer per-item shape including brand/rating. */
  buildFeaturedProductItemList(products: Product[]): object {
    return {
      '@context': 'https://schema.org',
      '@type': 'ItemList',
      itemListElement: products.map((product, index) => ({
        '@type': 'ListItem',
        position: index + 1,
        url: `${environment.siteUrl}/product/${product.slug}`,
        item: {
          '@type': 'Product',
          name: product.name,
          image: product.imageUrl ?? undefined,
          brand: product.brandName ? { '@type': 'Brand', name: product.brandName } : undefined,
          offers: {
            '@type': 'Offer',
            url: `${environment.siteUrl}/product/${product.slug}`,
            priceCurrency: 'USD',
            price: (product.discountPrice ?? product.price).toFixed(2),
          },
          aggregateRating:
            product.rating != null && product.reviewCount > 0 ? this.buildAggregateRating(product.rating, product.reviewCount) : undefined,
        },
      })),
    };
  }

  /** A list of editorial content items (blog posts, buying guides, comparisons) linking to their own detail pages. */
  buildContentItemList(items: { title: string; slug: string }[], routePrefix: string, pageOffset = 0): object {
    return {
      '@context': 'https://schema.org',
      '@type': 'ItemList',
      itemListElement: items.map((item, index) => ({
        '@type': 'ListItem',
        position: pageOffset + index + 1,
        url: `${environment.siteUrl}${routePrefix}/${item.slug}`,
        name: item.title,
      })),
    };
  }

  buildArticle(config: ArticleConfig): object {
    return {
      '@context': 'https://schema.org',
      '@type': config.type,
      headline: config.headline,
      description: config.description ?? undefined,
      image: config.image ?? undefined,
      author: config.authorName ? this.buildPerson(config.authorName) : undefined,
      datePublished: config.publishedAt ?? undefined,
      dateModified: config.updatedAt ?? undefined,
      mainEntityOfPage: config.canonicalUrl,
    };
  }

  buildFaqPage(faqs: FaqItem[]): object {
    return {
      '@context': 'https://schema.org',
      '@type': 'FAQPage',
      mainEntity: faqs.map((faq) => ({
        '@type': 'Question',
        name: faq.question,
        acceptedAnswer: { '@type': 'Answer', text: faq.answer },
      })),
    };
  }

  buildBrand(brand: Brand, canonicalUrl: string): object {
    return {
      '@context': 'https://schema.org',
      '@type': 'Brand',
      name: brand.name,
      description: brand.description ?? undefined,
      logo: brand.logoUrl ?? undefined,
      url: canonicalUrl,
      sameAs: brand.websiteUrl ?? undefined,
      aggregateRating:
        brand.rating != null && brand.reviewCount > 0 ? this.buildAggregateRating(brand.rating, brand.reviewCount) : undefined,
    };
  }

  buildWebPage(config: WebPageConfig): object {
    return {
      '@context': 'https://schema.org',
      '@type': config.type ?? 'WebPage',
      name: config.name,
      description: config.description ?? undefined,
      url: config.url,
    };
  }

  buildAggregateRating(rating: number, reviewCount: number): object {
    return { '@type': 'AggregateRating', ratingValue: rating, reviewCount };
  }

  buildPerson(name: string): object {
    return { '@type': 'Person', name };
  }

  buildReview(config: ReviewConfig): object {
    return {
      '@type': 'Review',
      author: this.buildPerson(config.author),
      reviewBody: config.reviewBody ?? undefined,
      reviewRating: config.rating != null ? { '@type': 'Rating', ratingValue: config.rating } : undefined,
      datePublished: config.datePublished ?? undefined,
    };
  }
}
