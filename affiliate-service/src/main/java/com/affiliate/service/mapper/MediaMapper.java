package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.MediaResponse;
import com.affiliate.service.entity.Media;
import com.affiliate.service.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MediaMapper {

    private final MediaFolderMapper mediaFolderMapper;

    public MediaResponse toResponse(Media media) {
        User uploadedBy = media.getUploadedBy();

        return new MediaResponse(
                media.getUuid(),
                media.getFileName(),
                media.getOriginalFileName(),
                media.getFileExtension(),
                media.getMimeType(),
                media.getFileSize(),
                media.getChecksum(),
                media.getStorageProvider(),
                media.getPublicUrl(),
                media.getThumbnailUrl(),
                media.getModuleType(),
                media.getReferenceId(),
                mediaFolderMapper.toSummary(media.getFolder()),
                media.getWidth(),
                media.getHeight(),
                media.isActive(),
                media.isDeleted(),
                uploadedBy != null ? uploadedBy.getId() : null,
                uploadedBy != null ? uploadedBy.getFirstName() + " " + uploadedBy.getLastName() : null,
                media.getUploadedAt(),
                media.getCreatedAt(),
                media.getUpdatedAt()
        );
    }
}
