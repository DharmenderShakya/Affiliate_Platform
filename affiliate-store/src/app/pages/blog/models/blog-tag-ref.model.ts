/** Mirrors affiliate-api's TagResponse (name/slug/description). */
export interface BlogTagRef {
  id: string;
  name: string;
  slug: string;
  description: string | null;
}
