package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.TagRequest;
import com.affiliate.service.dto.response.TagResponse;
import com.affiliate.service.entity.Product;
import com.affiliate.service.entity.Tag;
import com.affiliate.service.exception.ProductNotFoundException;
import com.affiliate.service.exception.TagAlreadyExistsException;
import com.affiliate.service.exception.TagNotFoundException;
import com.affiliate.service.mapper.TagMapper;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.repository.TagRepository;
import com.affiliate.service.service.TagService;
import com.affiliate.service.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private final ProductRepository productRepository;
    private final TagMapper tagMapper;

    @Override
    public TagResponse create(TagRequest request) {
        String slug = resolveSlugForCreate(request);

        Tag tag = Tag.builder()
                .name(request.name().trim())
                .slug(slug)
                .description(request.description())
                .build();

        return tagMapper.toResponse(tagRepository.save(tag));
    }

    @Override
    public TagResponse update(UUID id, TagRequest request) {
        Tag tag = findTagOrThrow(id);

        tag.setSlug(resolveSlugForUpdate(tag, request));
        tag.setName(request.name().trim());
        tag.setDescription(request.description());

        return tagMapper.toResponse(tagRepository.save(tag));
    }

    @Override
    public void delete(UUID id) {
        tagRepository.delete(findTagOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public TagResponse getById(UUID id) {
        return tagMapper.toResponse(findTagOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagResponse> getAll() {
        return tagRepository.findAllByOrderByNameAsc().stream()
                .map(tagMapper::toResponse)
                .toList();
    }

    @Override
    public List<TagResponse> assignTagsToProduct(UUID productId, List<UUID> tagIds) {
        Product product = findProductOrThrow(productId);

        for (UUID tagId : tagIds) {
            product.addTag(findTagOrThrow(tagId));
        }
        productRepository.save(product);

        return toSortedResponses(product.getTags());
    }

    @Override
    public List<TagResponse> removeTagFromProduct(UUID productId, UUID tagId) {
        Product product = findProductOrThrow(productId);

        product.removeTag(findTagOrThrow(tagId));
        productRepository.save(product);

        return toSortedResponses(product.getTags());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagResponse> getProductTags(UUID productId) {
        return toSortedResponses(findProductOrThrow(productId).getTags());
    }

    private List<TagResponse> toSortedResponses(Set<Tag> tags) {
        return tags.stream()
                .map(tagMapper::toResponse)
                .sorted(Comparator.comparing(TagResponse::name))
                .toList();
    }

    private Product findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Tag findTagOrThrow(UUID id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new TagNotFoundException(id));
    }

    private String resolveSlugForCreate(TagRequest request) {
        boolean autoGenerate = request.slug() == null || request.slug().isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? request.name() : request.slug());

        if (autoGenerate) {
            return generateUniqueSlug(base, null);
        }

        if (tagRepository.existsBySlug(base)) {
            throw new TagAlreadyExistsException(base);
        }
        return base;
    }

    private String resolveSlugForUpdate(Tag tag, TagRequest request) {
        boolean autoGenerate = request.slug() == null || request.slug().isBlank();
        String base = SlugUtil.toSlug(autoGenerate ? request.name() : request.slug());

        if (base.equals(tag.getSlug())) {
            return base;
        }

        if (autoGenerate) {
            return generateUniqueSlug(base, tag.getId());
        }

        if (tagRepository.existsBySlug(base)) {
            throw new TagAlreadyExistsException(base);
        }
        return base;
    }

    private String generateUniqueSlug(String base, UUID excludingId) {
        String candidate = base;
        int suffix = 2;
        while (isSlugTaken(candidate, excludingId)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private boolean isSlugTaken(String slug, UUID excludingId) {
        return tagRepository.findBySlug(slug)
                .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                .isPresent();
    }
}
