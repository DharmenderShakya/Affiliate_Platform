/**
 * Shape of the JSON body the backend's GlobalExceptionHandler writes for
 * every error response (validation failures additionally populate
 * fieldErrors). Type HttpErrorResponse.error as this to read `.message`/
 * `.fieldErrors` without `any`.
 */
export interface ApiResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string>;
}
