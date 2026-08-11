package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductRequest;
import com.affiliate.service.dto.request.ProductSearchRequest;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.entity.Category;
import com.affiliate.service.entity.Product;
import com.affiliate.service.exception.BrandNotFoundException;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.exception.InvalidProductPriceException;
import com.affiliate.service.exception.ProductAlreadyExistsException;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.mapper.ProductMapper;
import com.affiliate.service.repository.BrandRepository;
import com.affiliate.service.repository.CategoryRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.repository.ProductSpecification;
import com.affiliate.service.service.ProductService;
import com.affiliate.service.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponse create(ProductRequest request) {
        validatePricing(request);
        validateSkuAvailable(request.sku(), null);

        Category category = resolveCategory(request.categoryId());
        Brand brand = resolveBrand(request.brandId());
        String slug = resolveSlugForCreate(request);

        Product product = Product.builder()
                .name(request.name().trim())
                .slug(slug)
                .shortDescription(request.shortDescription())
                .description(request.description())
                .sku(normalizeSku(request.sku()))
                .price(request.price())
                .discountPrice(request.discountPrice())
                .affiliateUrl(request.affiliateUrl())
                .imageUrl(request.imageUrl())
                .category(category)
                .brand(brand)
                .rating(request.rating())
                .reviewCount(request.reviewCount() != null ? request.reviewCount() : 0)
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .active(request.active() != null ? request.active() : true)
                .featured(request.featured() != null ? request.featured() : false)
                .bestSeller(request.bestSeller() != null ? request.bestSeller() : false)
                .trending(request.trending() != null ? request.trending() : false)
                .build();

        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    public ProductResponse update(UUID id, ProductRequest request) {
        Product product = findProductOrThrow(id);

        validatePricing(request);
        validateSkuAvailable(request.sku(), product.getId());

        product.setCategory(resolveCategory(request.categoryId()));
        product.setBrand(resolveBrand(request.brandId()));
        product.setSlug(resolveSlugForUpdate(product, request));
        product.setName(request.name().trim());
        product.setShortDescription(request.shortDescription());
        product.setDescription(request.description());
        product.setSku(normalizeSku(request.sku()));
        product.setPrice(request.price());
        product.setDiscountPrice(request.discountPrice());
        product.setAffiliateUrl(request.affiliateUrl());
        product.setImageUrl(request.imageUrl());
        product.setRating(request.rating());

        if (request.displayOrder() != null) {
            product.setDisplayOrder(request.displayOrder());
        }
        if (request.active() != null) {
            product.setActive(request.active());
        }
        if (request.featured() != null) {
            product.setFeatured(request.featured());
        }
        if (request.bestSeller() != null) {
            product.setBestSeller(request.bestSeller());
        }
        if (request.trending() != null) {
            product.setTrending(request.trending());
        }
        if (request.reviewCount() != null) {
            product.setReviewCount(request.reviewCount());
        }

        return productMapper.toResponse(productRepository.save(product));
    }

    // Soft delete: stamp deleted_at instead of issuing a real DELETE. Product's
    // @SQLRestriction("deleted_at IS NULL") then hides it from every query.
    @Override
    public void delete(UUID id) {
        Product product = findProductOrThrow(id);
        product.setDeletedAt(Instant.now());
        productRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(UUID id) {
        return productMapper.toResponse(findProductOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ProductNotFoundException(slug));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> search(ProductSearchRequest criteria, Pageable pageable) {
        return productRepository.findAll(ProductSpecification.fromCriteria(criteria), pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getFeaturedProducts(Pageable pageable) {
        return productRepository.findByFeaturedTrueOrderByDisplayOrderAsc(pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getLatestProducts(Pageable pageable) {
        return productRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(productMapper::toResponse);
    }

    @Override
    public ProductResponse publish(UUID id) {
        Product product = findProductOrThrow(id);
        product.setPublished(true);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    public ProductResponse unpublish(UUID id) {
        Product product = findProductOrThrow(id);
        product.setPublished(false);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    public ProductResponse activate(UUID id) {
        Product product = findProductOrThrow(id);
        product.setActive(true);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    public ProductResponse deactivate(UUID id) {
        Product product = findProductOrThrow(id);
        product.setActive(false);
        return productMapper.toResponse(productRepository.save(product));
    }

    private Product findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Category resolveCategory(UUID categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
    }

    private Brand resolveBrand(UUID brandId) {
        if (brandId == null) {
            return null;
        }
        return brandRepository.findById(brandId)
                .orElseThrow(() -> new BrandNotFoundException(brandId));
    }

    private void validatePricing(ProductRequest request) {
        if (request.discountPrice() != null && request.discountPrice().compareTo(request.price()) >= 0) {
            throw new InvalidProductPriceException("discountPrice must be less than price");
        }
    }

    private String normalizeSku(String sku) {
        return sku == null || sku.isBlank() ? null : sku.trim();
    }

    private void validateSkuAvailable(String sku, UUID excludingId) {
        String normalized = normalizeSku(sku);
        if (normalized == null) {
            return;
        }

        productRepository.findBySku(normalized)
                .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                .ifPresent(existing -> {
                    throw ProductAlreadyExistsException.forSku(normalized);
                });
    }

    private String resolveSlugForCreate(ProductRequest request) {
        boolean autoGenerate = request.slug() == null || request.slug().isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? request.name() : request.slug());

        if (autoGenerate) {
            return generateUniqueSlug(base, null);
        }

        if (productRepository.existsBySlug(base)) {
            throw ProductAlreadyExistsException.forSlug(base);
        }
        return base;
    }

    private String resolveSlugForUpdate(Product product, ProductRequest request) {
        boolean autoGenerate = request.slug() == null || request.slug().isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? request.name() : request.slug());

        if (base.equals(product.getSlug())) {
            return base;
        }

        if (autoGenerate) {
            return generateUniqueSlug(base, product.getId());
        }

        if (productRepository.existsBySlug(base)) {
            throw ProductAlreadyExistsException.forSlug(base);
        }
        return base;
    }

    // Auto-generated slugs silently resolve collisions with a numeric suffix;
    // an explicitly-supplied slug that collides fails loudly instead (see
    // resolveSlugForCreate/Update), since that's an intentional user choice.
    private String generateUniqueSlug(String base, UUID excludingId) {
        String candidate = base;
        int suffix = 2;
        while (isSlugTaken(candidate, excludingId)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private boolean isSlugTaken(String slug, UUID excludingId) {
        return productRepository.findBySlug(slug)
                .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                .isPresent();
    }
}
