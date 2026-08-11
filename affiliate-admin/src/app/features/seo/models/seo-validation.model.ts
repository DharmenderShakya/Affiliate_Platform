/**
 * Non-persisting pre-flight check from POST /seo/validate. `errors` are structural problems that
 * create/update would reject outright (e.g. missing urlPath for a CUSTOM_PAGE); `warnings` are
 * advisory (e.g. suboptimal title length, missing OG image) and don't block saving.
 */
export interface SeoValidationResult {
  valid: boolean;
  errors: string[];
  warnings: string[];
}
