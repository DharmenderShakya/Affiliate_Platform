package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.MediaFolderResponse;
import com.affiliate.service.dto.response.MediaFolderSummary;
import com.affiliate.service.entity.MediaFolder;
import org.springframework.stereotype.Component;

@Component
public class MediaFolderMapper {

    public MediaFolderSummary toSummary(MediaFolder folder) {
        if (folder == null) {
            return null;
        }
        return new MediaFolderSummary(folder.getUuid(), folder.getFolderName(), folder.getFolderPath());
    }

    public MediaFolderResponse toResponse(MediaFolder folder) {
        MediaFolder parent = folder.getParentFolder();
        return new MediaFolderResponse(
                folder.getUuid(),
                folder.getFolderName(),
                folder.getFolderPath(),
                parent != null ? parent.getUuid() : null,
                parent != null ? parent.getFolderName() : null,
                folder.isActive(),
                folder.getCreatedAt(),
                folder.getUpdatedAt()
        );
    }
}
