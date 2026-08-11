package com.affiliate.service.service;

import com.affiliate.service.dto.request.TagRequest;
import com.affiliate.service.dto.response.TagResponse;

import java.util.List;
import java.util.UUID;

public interface TagService {

    TagResponse create(TagRequest request);

    TagResponse update(UUID id, TagRequest request);

    void delete(UUID id);

    TagResponse getById(UUID id);

    List<TagResponse> getAll();

    List<TagResponse> assignTagsToProduct(UUID productId, List<UUID> tagIds);

    List<TagResponse> removeTagFromProduct(UUID productId, UUID tagId);

    List<TagResponse> getProductTags(UUID productId);
}
