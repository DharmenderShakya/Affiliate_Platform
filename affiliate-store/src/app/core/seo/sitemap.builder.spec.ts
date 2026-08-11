import { buildSitemapIndex, buildUrlSet, chunkArray, escapeXml } from './sitemap.builder';

describe('sitemap.builder', () => {
  describe('escapeXml', () => {
    it('escapes all five XML special characters', () => {
      expect(escapeXml(`a & b < c > d "e" 'f'`)).toBe('a &amp; b &lt; c &gt; d &quot;e&quot; &apos;f&apos;');
    });

    it('leaves ordinary text untouched', () => {
      expect(escapeXml('nike-air-max-90')).toBe('nike-air-max-90');
    });
  });

  describe('buildUrlSet', () => {
    it('produces a valid urlset with one <url> per entry', () => {
      const xml = buildUrlSet([
        { loc: 'https://example.com/product/a', lastmod: '2026-01-01T00:00:00Z' },
        { loc: 'https://example.com/product/b' },
      ]);
      expect(xml).toContain('<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">');
      expect((xml.match(/<url>/g) ?? []).length).toBe(2);
      expect(xml).toContain('<loc>https://example.com/product/a</loc>');
      expect(xml).toContain('<lastmod>2026-01-01T00:00:00Z</lastmod>');
    });

    it('omits <lastmod> when not provided, never fabricating a date', () => {
      const xml = buildUrlSet([{ loc: 'https://example.com/product/a' }]);
      expect(xml).not.toContain('<lastmod>');
    });

    it('XML-escapes URLs containing special characters', () => {
      const xml = buildUrlSet([{ loc: 'https://example.com/search?q=a&b' }]);
      expect(xml).toContain('q=a&amp;b');
      expect(xml).not.toContain('q=a&b<');
    });

    it('produces a well-formed empty urlset for zero entries', () => {
      const xml = buildUrlSet([]);
      expect(xml).toContain('<urlset');
      expect(xml).toContain('</urlset>');
      expect(xml).not.toContain('<url>');
    });
  });

  describe('buildSitemapIndex', () => {
    it('produces a valid sitemapindex with one <sitemap> per entry', () => {
      const xml = buildSitemapIndex([{ loc: 'https://example.com/sitemap-products.xml' }, { loc: 'https://example.com/sitemap-blogs.xml' }]);
      expect(xml).toContain('<sitemapindex xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">');
      expect((xml.match(/<sitemap>/g) ?? []).length).toBe(2);
    });
  });

  describe('chunkArray', () => {
    it('returns a single empty chunk for an empty array (never zero chunks)', () => {
      expect(chunkArray([], 10)).toEqual([[]]);
    });

    it('does not split when under the chunk size', () => {
      expect(chunkArray([1, 2, 3], 10)).toEqual([[1, 2, 3]]);
    });

    it('splits into multiple chunks once the array exceeds the chunk size', () => {
      const items = Array.from({ length: 25 }, (_, i) => i);
      const chunks = chunkArray(items, 10);
      expect(chunks.length).toBe(3);
      expect(chunks[0].length).toBe(10);
      expect(chunks[2].length).toBe(5);
    });
  });
});
