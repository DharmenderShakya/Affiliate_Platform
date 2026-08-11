/** Shared shape — mirrors both affiliate-api's ProductFaqResponse and BrandFaqResponse (identical fields). */
export interface FaqItem {
  id: string;
  question: string;
  answer: string;
  displayOrder: number;
}
