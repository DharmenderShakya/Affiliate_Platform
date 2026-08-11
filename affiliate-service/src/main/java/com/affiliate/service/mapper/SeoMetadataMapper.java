package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.SeoMetadataResponse;
import com.affiliate.service.entity.SeoMetadata;
import org.springframework.stereotype.Component;

@Component
public class SeoMetadataMapper {

    public SeoMetadataResponse toResponse(SeoMetadata metadata) {
        return new SeoMetadataResponse(
                metadata.getId(),
                metadata.getEntityType(),
                metadata.getEntityId(),
                metadata.getUrlPath(),
                metadata.getMetaTitle(),
                metadata.getMetaDescription(),
                metadata.getMetaKeywords(),
                metadata.getCanonicalUrl(),
                metadata.isRobotsIndex(),
                metadata.isRobotsFollow(),
                metadata.getOgTitle(),
                metadata.getOgDescription(),
                metadata.getOgImageUrl(),
                metadata.getTwitterTitle(),
                metadata.getTwitterDescription(),
                metadata.getTwitterImageUrl(),
                metadata.getCreatedAt(),
                metadata.getUpdatedAt()
        );
    }
}
