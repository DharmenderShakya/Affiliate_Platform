export interface SitemapUrl {
  loc: string;
  lastmod?: string | null;
}

/** Escapes the five XML special characters — mandatory for any value interpolated into the sitemap (slugs/titles can contain &, quotes, etc). */
export function escapeXml(value: string): string {
  return value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&apos;');
}

/** Splits `lastmod` off an ISO datetime if needed — sitemaps want a date (YYYY-MM-DD) or full ISO 8601, both valid; we pass through ISO as-is when present. */
function formatLastmod(lastmod?: string | null): string | null {
  if (!lastmod) {
    return null;
  }
  return lastmod;
}

function buildUrlEntry(url: SitemapUrl): string {
  const lastmod = formatLastmod(url.lastmod);
  return ['  <url>', `    <loc>${escapeXml(url.loc)}</loc>`, lastmod ? `    <lastmod>${escapeXml(lastmod)}</lastmod>` : null, '  </url>']
    .filter((line): line is string => line !== null)
    .join('\n');
}

/** A <urlset> sitemap — the actual list of indexable pages for one content type. */
export function buildUrlSet(urls: SitemapUrl[]): string {
  const body = urls.map(buildUrlEntry).join('\n');
  return `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${body}\n</urlset>\n`;
}

/** A <sitemapindex> — points to the per-content-type child sitemaps (see registerSitemapRoutes). */
export function buildSitemapIndex(sitemaps: SitemapUrl[]): string {
  const body = sitemaps
    .map((sitemap) => {
      const lastmod = formatLastmod(sitemap.lastmod);
      return ['  <sitemap>', `    <loc>${escapeXml(sitemap.loc)}</loc>`, lastmod ? `    <lastmod>${escapeXml(lastmod)}</lastmod>` : null, '  </sitemap>']
        .filter((line): line is string => line !== null)
        .join('\n');
    })
    .join('\n');
  return `<?xml version="1.0" encoding="UTF-8"?>\n<sitemapindex xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${body}\n</sitemapindex>\n`;
}

/** Splits a URL list into chunks no larger than `size` — the seam that lets a single content type grow into sitemap-products-1.xml, sitemap-products-2.xml, etc. without any other code changing. */
export function chunkArray<T>(items: T[], size: number): T[][] {
  if (items.length === 0) {
    return [[]];
  }
  const chunks: T[][] = [];
  for (let i = 0; i < items.length; i += size) {
    chunks.push(items.slice(i, i + size));
  }
  return chunks;
}
