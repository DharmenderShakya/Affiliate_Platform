/**
 * affiliate-api only ever supplies a flat author name (firstName + lastName)
 * on blog articles - no bio, profile image, or social links exist anywhere
 * in the schema. This model intentionally has no such fields; components
 * must never fabricate them.
 */
export interface BlogAuthor {
  name: string | null;
}
