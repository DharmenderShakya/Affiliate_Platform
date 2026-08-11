package com.affiliate.service.service;

import com.affiliate.service.dto.response.CategoryFiltersResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreCategorySummary;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;

public interface StoreCategoryDetailService {

    StoreCategorySummary getDetail(String slug);

    Page<ProductResponse> getProducts(
            String slug, String keyword, String brand, BigDecimal minPrice, BigDecimal maxPrice, BigDecimal rating,
            String availability, Boolean discount, Boolean featured, Boolean trending, Boolean bestSeller,
            String sort, Integer page, Integer size);

    CategoryFiltersResponse getFilters(String slug);
}
