export type ProsConsType = 'PRO' | 'CON';

/** Shared shape — mirrors both affiliate-api's ProductProsConsResponse and BrandProsConsResponse (identical fields). */
export interface ProsConsItem {
  id: string;
  type: ProsConsType;
  text: string;
  displayOrder: number;
}
