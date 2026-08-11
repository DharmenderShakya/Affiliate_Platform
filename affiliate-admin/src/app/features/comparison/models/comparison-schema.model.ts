/**
 * Deterministic Schema.org ItemList JSON-LD for a comparison (GET /comparisons/{id}/schema),
 * listing the compared products as Product/Offer entries. Built server-side from the
 * comparison's own fields - not AI-generated, not persisted.
 */
export interface SchemaOrgOffer {
  '@type': string;
  price: string;
  priceCurrency: string;
  availability: string;
}

export interface SchemaOrgComparisonProduct {
  '@type': string;
  name: string;
  image: string;
  url: string;
  offers: SchemaOrgOffer;
}

export interface SchemaOrgComparisonListItem {
  '@type': string;
  position: number;
  item: SchemaOrgComparisonProduct;
}

export interface SchemaOrgComparisonResponse {
  '@context': string;
  '@type': string;
  name: string;
  description: string;
  numberOfItems: number;
  itemListElement: SchemaOrgComparisonListItem[];
}
