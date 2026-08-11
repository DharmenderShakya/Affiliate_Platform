import { buildRobotsTxt, DISALLOWED_PATHS } from './robots-txt.builder';

describe('robots-txt.builder', () => {
  it('uses the given siteUrl for the Sitemap directive instead of a hardcoded domain', () => {
    const txt = buildRobotsTxt('https://staging.example.com', []);
    expect(txt).toContain('Sitemap: https://staging.example.com/sitemap.xml');
  });

  it('reflects a different siteUrl for a different environment (proves nothing is hardcoded)', () => {
    const dev = buildRobotsTxt('http://localhost:4300', []);
    const prod = buildRobotsTxt('https://www.affiliatestore.com', []);
    expect(dev).toContain('http://localhost:4300/sitemap.xml');
    expect(prod).toContain('https://www.affiliatestore.com/sitemap.xml');
  });

  it('always allows / by default', () => {
    expect(buildRobotsTxt('https://example.com', [])).toContain('Allow: /');
  });

  it('emits one Disallow line per given path', () => {
    const txt = buildRobotsTxt('https://example.com', ['/search', '/wishlist']);
    expect(txt).toContain('Disallow: /search');
    expect(txt).toContain('Disallow: /wishlist');
  });

  it('DISALLOWED_PATHS covers every user-specific/internal route the spec calls out, and nothing else', () => {
    expect(DISALLOWED_PATHS).toEqual(['/admin', '/search', '/wishlist', '/compare', '/recently-viewed']);
  });

  it('never disallows public content routes', () => {
    const txt = buildRobotsTxt('https://example.com', [...DISALLOWED_PATHS]);
    for (const publicPath of ['/products', '/category', '/brand', '/blog', '/buying-guide', '/comparison']) {
      expect(txt).not.toContain(`Disallow: ${publicPath}`);
    }
  });
});
