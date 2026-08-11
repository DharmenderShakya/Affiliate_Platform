package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductProsConsRequest;
import com.affiliate.service.dto.response.ProductProsConsResponse;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.ProductProsCons;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.exception.ProductProsConsNotFoundException;
import com.affiliate.service.mapper.ProductProsConsMapper;
import com.affiliate.service.repository.ProductProsConsRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.ProductProsConsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductProsConsServiceImpl implements ProductProsConsService {

    private final ProductProsConsRepository repository;
    private final ProductRepository productRepository;
    private final ProductProsConsMapper mapper;

    @Override
    public ProductProsConsResponse create(UUID productId, ProductProsConsRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        ProductProsCons entity = ProductProsCons.builder()
                .product(product)
                .type(request.type())
                .text(request.text().trim())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public ProductProsConsResponse update(UUID id, ProductProsConsRequest request) {
        ProductProsCons entity = findOrThrow(id);
        entity.setType(request.type());
        entity.setText(request.text().trim());
        if (request.displayOrder() != null) {
            entity.setDisplayOrder(request.displayOrder());
        }
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        repository.delete(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductProsConsResponse> getByProduct(UUID productId) {
        return repository.findByProductIdOrderByDisplayOrderAsc(productId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private ProductProsCons findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ProductProsConsNotFoundException(id));
    }
}
