/**
 * Shape of GET /blog-articles/tags - a usage summary (tags on at least one PUBLISHED
 * article, with a count), NOT a full tag catalog. There is no /tags REST controller in
 * this backend (TagService/TagRepository exist but aren't exposed), so this is the only
 * tag data available to the admin UI; the tag picker built on it is necessarily best-effort.
 */
export interface BlogTagSummary {
  tagId: string;
  tagName: string;
  tagSlug: string;
  articleCount: number;
}
