package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.ProductFaqRequest;
import com.affiliate.service.dto.response.ProductFaqResponse;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.ProductFaq;
import com.affiliate.service.exception.ProductFaqNotFoundException;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.mapper.ProductFaqMapper;
import com.affiliate.service.repository.ProductFaqRepository;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.ProductFaqService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductFaqServiceImpl implements ProductFaqService {

    private final ProductFaqRepository repository;
    private final ProductRepository productRepository;
    private final ProductFaqMapper mapper;

    @Override
    public ProductFaqResponse create(UUID productId, ProductFaqRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        ProductFaq entity = ProductFaq.builder()
                .product(product)
                .question(request.question().trim())
                .answer(request.answer().trim())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public ProductFaqResponse update(UUID id, ProductFaqRequest request) {
        ProductFaq entity = findOrThrow(id);
        entity.setQuestion(request.question().trim());
        entity.setAnswer(request.answer().trim());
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
    public List<ProductFaqResponse> getByProduct(UUID productId) {
        return repository.findByProductIdOrderByDisplayOrderAsc(productId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private ProductFaq findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ProductFaqNotFoundException(id));
    }
}
