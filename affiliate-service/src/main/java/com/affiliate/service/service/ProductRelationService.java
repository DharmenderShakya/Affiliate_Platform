package com.affiliate.service.service;

import com.affiliate.service.dto.response.ProductResponse;

import java.util.List;
import java.util.UUID;

public interface ProductRelationService {

    List<ProductResponse> addRelatedProduct(UUID productId, UUID relatedProductId);

    List<ProductResponse> removeRelatedProduct(UUID productId, UUID relatedProductId);

    List<ProductResponse> getRelatedProducts(UUID productId);

    List<ProductResponse> addCrossSellProduct(UUID productId, UUID crossSellProductId);

    List<ProductResponse> removeCrossSellProduct(UUID productId, UUID crossSellProductId);

    List<ProductResponse> getCrossSellProducts(UUID productId);

    List<ProductResponse> addUpSellProduct(UUID productId, UUID upSellProductId);

    List<ProductResponse> removeUpSellProduct(UUID productId, UUID upSellProductId);

    List<ProductResponse> getUpSellProducts(UUID productId);
}
