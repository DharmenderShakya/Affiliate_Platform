/** Mirrors affiliate-api's BuyingGuideSectionResponse - one admin-authored, titled content block (e.g. "How We Tested", "Buying Factors"). */
export interface BuyingGuideSection {
  id: string;
  buyingGuideId: string;
  title: string;
  content: string;
  displayOrder: number;
}
