/** Mirrors affiliate-api's ComparisonAttributeValueResponse - one compared product's value for a given attribute row. */
export interface ComparisonAttributeValue {
  id: string;
  comparisonProductId: string;
  value: string;
}

/**
 * Mirrors affiliate-api's ComparisonAttributeResponse - one row of the
 * dynamic comparison table (e.g. "Weight", "Battery Life"). Columns are
 * NOT hardcoded: the set of attributes and how many products they cover is
 * entirely backend-driven, generated from the compared products' own specs.
 */
export interface ComparisonAttribute {
  id: string;
  comparisonId: string;
  name: string;
  displayOrder: number;
  values: ComparisonAttributeValue[];
}
