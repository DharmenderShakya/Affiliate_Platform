package com.affiliate.service.repository;

import com.affiliate.service.dto.request.MediaSearchRequest;
import com.affiliate.service.entity.Media;
import com.affiliate.service.entity.MediaType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class MediaSpecification {

    // Mirrors the "Supported File Types" grouping from the media module spec.
    private static final Map<MediaType, List<String>> EXTENSIONS_BY_TYPE = Map.of(
            MediaType.IMAGE, List.of("jpg", "jpeg", "png", "webp", "svg"),
            MediaType.DOCUMENT, List.of("pdf", "docx", "xlsx"),
            MediaType.VIDEO, List.of("mp4")
    );

    private MediaSpecification() {
    }

    public static Specification<Media> fromCriteria(MediaSearchRequest criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.keyword() != null && !criteria.keyword().isBlank()) {
                String pattern = "%" + criteria.keyword().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("originalFileName")), pattern),
                        cb.like(cb.lower(root.get("fileName")), pattern)
                ));
            }
            if (criteria.moduleType() != null) {
                predicates.add(cb.equal(root.get("moduleType"), criteria.moduleType()));
            }
            if (criteria.referenceId() != null) {
                predicates.add(cb.equal(root.get("referenceId"), criteria.referenceId()));
            }
            if (criteria.folderId() != null) {
                predicates.add(cb.equal(root.get("folder").get("id"), criteria.folderId()));
            }
            if (criteria.mediaType() != null) {
                predicates.add(cb.lower(root.get("fileExtension")).in(EXTENSIONS_BY_TYPE.get(criteria.mediaType())));
            }
            if (criteria.active() != null) {
                predicates.add(cb.equal(root.get("active"), criteria.active()));
            }
            if (criteria.deleted() != null) {
                predicates.add(cb.equal(root.get("deleted"), criteria.deleted()));
            }
            if (criteria.storageProvider() != null) {
                predicates.add(cb.equal(root.get("storageProvider"), criteria.storageProvider()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
