package com.affiliate.service.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleEmailAlreadyExists(EmailAlreadyExistsException ex,
                                                                          HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler({InvalidCredentialsException.class, BadCredentialsException.class})
    public ResponseEntity<Map<String, Object>> handleInvalidCredentials(RuntimeException ex,
                                                                          HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, "Invalid email or password", request);
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidRefreshToken(InvalidRefreshTokenException ex,
                                                                           HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(UserNotFoundException ex,
                                                                     HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleCategoryNotFound(CategoryNotFoundException ex,
                                                                        HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(CategoryAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleCategoryAlreadyExists(CategoryAlreadyExistsException ex,
                                                                             HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidCategoryHierarchyException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCategoryHierarchy(InvalidCategoryHierarchyException ex,
                                                                                HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(CategoryFaqNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleCategoryFaqNotFound(CategoryFaqNotFoundException ex,
                                                                            HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(CategoryPageSectionNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleCategoryPageSectionNotFound(CategoryPageSectionNotFoundException ex,
                                                                                    HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BrandNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBrandNotFound(BrandNotFoundException ex,
                                                                     HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BrandAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleBrandAlreadyExists(BrandAlreadyExistsException ex,
                                                                          HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidImageUrlException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidImageUrl(InvalidImageUrlException ex,
                                                                       HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(ProductProsConsNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductProsConsNotFound(ProductProsConsNotFoundException ex,
                                                                                HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BrandProsConsNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBrandProsConsNotFound(BrandProsConsNotFoundException ex,
                                                                              HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BrandReviewNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBrandReviewNotFound(BrandReviewNotFoundException ex,
                                                                            HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BrandFaqNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBrandFaqNotFound(BrandFaqNotFoundException ex,
                                                                         HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ProductRatingBreakdownNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductRatingBreakdownNotFound(ProductRatingBreakdownNotFoundException ex,
                                                                                       HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ProductFaqNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductFaqNotFound(ProductFaqNotFoundException ex,
                                                                           HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ProductReviewNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductReviewNotFound(ProductReviewNotFoundException ex,
                                                                              HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BannerNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBannerNotFound(BannerNotFoundException ex,
                                                                       HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductNotFound(ProductNotFoundException ex,
                                                                       HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ProductAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleProductAlreadyExists(ProductAlreadyExistsException ex,
                                                                            HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidProductPriceException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidProductPrice(InvalidProductPriceException ex,
                                                                           HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(ProductSpecificationNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductSpecificationNotFound(ProductSpecificationNotFoundException ex,
                                                                                    HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ProductAttributeNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductAttributeNotFound(ProductAttributeNotFoundException ex,
                                                                                HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(TagNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleTagNotFound(TagNotFoundException ex,
                                                                   HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(TagAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleTagAlreadyExists(TagAlreadyExistsException ex,
                                                                        HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(ProductImageNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductImageNotFound(ProductImageNotFoundException ex,
                                                                            HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidProductRelationException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidProductRelation(InvalidProductRelationException ex,
                                                                              HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(AiProviderNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAiProviderNotFound(AiProviderNotFoundException ex,
                                                                          HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(AiProviderAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleAiProviderAlreadyExists(AiProviderAlreadyExistsException ex,
                                                                               HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(AiGenerationRequestNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAiGenerationRequestNotFound(AiGenerationRequestNotFoundException ex,
                                                                                   HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(NoDefaultAiProviderException.class)
    public ResponseEntity<Map<String, Object>> handleNoDefaultAiProvider(NoDefaultAiProviderException ex,
                                                                           HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler({AiProviderException.class, UnsupportedAiProviderException.class})
    public ResponseEntity<Map<String, Object>> handleAiProviderFailure(RuntimeException ex,
                                                                         HttpServletRequest request) {
        return build(HttpStatus.BAD_GATEWAY, ex.getMessage(), request);
    }

    @ExceptionHandler(PromptTemplateNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handlePromptTemplateNotFound(PromptTemplateNotFoundException ex,
                                                                              HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(PromptTemplateAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handlePromptTemplateAlreadyExists(PromptTemplateAlreadyExistsException ex,
                                                                                   HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(PromptTemplateVersionNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handlePromptTemplateVersionNotFound(PromptTemplateVersionNotFoundException ex,
                                                                                     HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidRetryStateException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidRetryState(InvalidRetryStateException ex,
                                                                         HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MaxRetryAttemptsExceededException.class)
    public ResponseEntity<Map<String, Object>> handleMaxRetryAttemptsExceeded(MaxRetryAttemptsExceededException ex,
                                                                                HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(BlogArticleNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBlogArticleNotFound(BlogArticleNotFoundException ex,
                                                                          HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BlogArticleAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleBlogArticleAlreadyExists(BlogArticleAlreadyExistsException ex,
                                                                                HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidBlogStatusTransitionException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidBlogStatusTransition(InvalidBlogStatusTransitionException ex,
                                                                                   HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidAiGenerationContentTypeException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidAiGenerationContentType(InvalidAiGenerationContentTypeException ex,
                                                                                      HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(AiGenerationNotCompletedException.class)
    public ResponseEntity<Map<String, Object>> handleAiGenerationNotCompleted(AiGenerationNotCompletedException ex,
                                                                                HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(BuyingGuideNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBuyingGuideNotFound(BuyingGuideNotFoundException ex,
                                                                          HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BuyingGuideAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleBuyingGuideAlreadyExists(BuyingGuideAlreadyExistsException ex,
                                                                               HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidBuyingGuideStatusTransitionException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidBuyingGuideStatusTransition(
            InvalidBuyingGuideStatusTransitionException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(BuyingGuideProductNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBuyingGuideProductNotFound(BuyingGuideProductNotFoundException ex,
                                                                                 HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateBuyingGuideProductException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateBuyingGuideProduct(DuplicateBuyingGuideProductException ex,
                                                                                  HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(BuyingGuideSectionNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBuyingGuideSectionNotFound(BuyingGuideSectionNotFoundException ex,
                                                                                 HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BuyingGuideFaqNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBuyingGuideFaqNotFound(BuyingGuideFaqNotFoundException ex,
                                                                              HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ComparisonFaqNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleComparisonFaqNotFound(ComparisonFaqNotFoundException ex,
                                                                             HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ComparisonSectionNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleComparisonSectionNotFound(ComparisonSectionNotFoundException ex,
                                                                                 HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BlogFaqNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBlogFaqNotFound(BlogFaqNotFoundException ex,
                                                                       HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidProductRankingException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidProductRanking(InvalidProductRankingException ex,
                                                                             HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(ComparisonNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleComparisonNotFound(ComparisonNotFoundException ex,
                                                                          HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ComparisonAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleComparisonAlreadyExists(ComparisonAlreadyExistsException ex,
                                                                                HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidComparisonStatusTransitionException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidComparisonStatusTransition(
            InvalidComparisonStatusTransitionException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(ComparisonProductNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleComparisonProductNotFound(ComparisonProductNotFoundException ex,
                                                                                  HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateComparisonProductException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateComparisonProduct(DuplicateComparisonProductException ex,
                                                                                  HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(SeoMetadataNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSeoMetadataNotFound(SeoMetadataNotFoundException ex,
                                                                          HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(SeoMetadataAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleSeoMetadataAlreadyExists(SeoMetadataAlreadyExistsException ex,
                                                                               HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(SeoEntityReferenceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSeoEntityReferenceNotFound(SeoEntityReferenceNotFoundException ex,
                                                                                 HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidSeoMetadataException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidSeoMetadata(InvalidSeoMetadataException ex,
                                                                         HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex,
                                                                  HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        Map<String, Object> body = baseBody(HttpStatus.BAD_REQUEST, "Validation failed", request);
        body.put("fieldErrors", fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(RedirectNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleRedirectNotFound(RedirectNotFoundException ex,
                                                                       HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(RedirectAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleRedirectAlreadyExists(RedirectAlreadyExistsException ex,
                                                                            HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidRedirectException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidRedirect(InvalidRedirectException ex,
                                                                       HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex,
                                                                            HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Uploaded file exceeds the maximum allowed size", request);
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<Map<String, Object>> handleMissingRequestPart(MissingServletRequestPartException ex,
                                                                         HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MediaNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleMediaNotFound(MediaNotFoundException ex,
                                                                     HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(MediaFolderNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleMediaFolderNotFound(MediaFolderNotFoundException ex,
                                                                          HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidMediaException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidMedia(InvalidMediaException ex,
                                                                    HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateMediaException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateMedia(DuplicateMediaException ex,
                                                                      HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(MediaFolderAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleMediaFolderAlreadyExists(MediaFolderAlreadyExistsException ex,
                                                                                HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(SettingNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSettingNotFound(SettingNotFoundException ex,
                                                                       HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(SettingGroupNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSettingGroupNotFound(SettingGroupNotFoundException ex,
                                                                            HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(SettingAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleSettingAlreadyExists(SettingAlreadyExistsException ex,
                                                                            HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(SettingGroupAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleSettingGroupAlreadyExists(SettingGroupAlreadyExistsException ex,
                                                                                 HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidSettingException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidSetting(InvalidSettingException ex,
                                                                      HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(SettingEncryptionException.class)
    public ResponseEntity<Map<String, Object>> handleSettingEncryption(SettingEncryptionException ex,
                                                                         HttpServletRequest request) {
        log.error("Setting encryption/decryption failed", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to process an encrypted setting value", request);
    }

    @ExceptionHandler(UnsupportedStorageProviderException.class)
    public ResponseEntity<Map<String, Object>> handleUnsupportedStorageProvider(UnsupportedStorageProviderException ex,
                                                                                  HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MediaStorageException.class)
    public ResponseEntity<Map<String, Object>> handleMediaStorage(MediaStorageException ex,
                                                                    HttpServletRequest request) {
        log.error("Media storage operation failed", ex);
        return build(HttpStatus.BAD_GATEWAY, ex.getMessage(), request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParameter(MissingServletRequestParameterException ex,
                                                                        HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                                    HttpServletRequest request) {
        String message = "Invalid value '%s' for parameter '%s'".formatted(ex.getValue(), ex.getName());
        return build(HttpStatus.BAD_REQUEST, message, request);
    }

    // Spring Security 6's @PreAuthorize denial (method-security AOP, thrown inside the
    // handler invocation) - distinct from the URL-level AccessDeniedException that
    // JwtAccessDeniedHandler covers via the filter chain. Without this handler it falls
    // through to handleUnexpected() below and surfaces as a 500 instead of a 403.
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAuthorizationDenied(AuthorizationDeniedException ex,
                                                                            HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, "You do not have permission to access this resource", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", request);
    }

    private ResponseEntity<Map<String, Object>> build(HttpStatus status, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(baseBody(status, message, request));
    }

    private Map<String, Object> baseBody(HttpStatus status, String message, HttpServletRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.put("path", request.getRequestURI());
        return body;
    }
}
