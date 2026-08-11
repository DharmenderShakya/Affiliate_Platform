/**
 * Pure robots.txt text builder — no I/O, no environment coupling (the
 * caller passes the resolved site URL so this stays trivially testable and
 * never hardcodes a production domain). Consumed by src/robots.route.ts
 * (the actual Express /robots.txt handler) at the SSR server layer.
 */
export function buildRobotsTxt(siteUrl: string, disallowPaths: string[]): string {
  const lines = ['User-agent: *', 'Allow: /', ...disallowPaths.map((path) => `Disallow: ${path}`), '', `Sitemap: ${siteUrl}/sitemap.xml`];
  return lines.join('\n') + '\n';
}

/**
 * Paths that must never be exposed to search engines — kept in one place so
 * robots.txt and every noindex page agree. /admin has no route in
 * affiliate-store today (it's a separate app/deployment) but is disallowed
 * defensively per the spec's example, in case one is ever added here.
 */
export const DISALLOWED_PATHS = ['/admin', '/search', '/wishlist', '/compare', '/recently-viewed'] as const;
