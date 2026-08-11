/** One heading extracted from the article's rendered content, used to build the Table of Contents. */
export interface BlogTocEntry {
  id: string;
  label: string;
  level: 2 | 3;
}
