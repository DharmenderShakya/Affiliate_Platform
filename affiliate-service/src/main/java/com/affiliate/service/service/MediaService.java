package com.affiliate.service.service;

import com.affiliate.service.dto.request.MediaMoveRequest;
import com.affiliate.service.dto.request.MediaRenameRequest;
import com.affiliate.service.dto.request.MediaSearchRequest;
import com.affiliate.service.dto.request.MediaUploadRequest;
import com.affiliate.service.dto.response.BulkDeleteResponse;
import com.affiliate.service.dto.response.BulkUploadResponse;
import com.affiliate.service.dto.response.MediaDownloadResponse;
import com.affiliate.service.dto.response.MediaDuplicateGroup;
import com.affiliate.service.dto.response.MediaResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface MediaService {

    MediaResponse upload(MultipartFile file, MediaUploadRequest request, UUID uploadedByUserId);

    List<MediaResponse> uploadMultiple(List<MultipartFile> files, MediaUploadRequest request, UUID uploadedByUserId);

    /**
     * Best-effort batch upload: one bad/duplicate file is reported as a
     * failure without aborting the rest, unlike {@link #uploadMultiple}.
     */
    BulkUploadResponse bulkUpload(List<MultipartFile> files, MediaUploadRequest request, UUID uploadedByUserId);

    MediaDownloadResponse download(UUID id);

    MediaResponse getById(UUID id);

    void delete(UUID id);

    /**
     * Best-effort batch soft delete: an id that doesn't exist is reported as
     * a failure without aborting the rest of the batch.
     */
    BulkDeleteResponse bulkDelete(List<UUID> ids);

    MediaResponse restore(UUID id);

    MediaResponse rename(UUID id, MediaRenameRequest request);

    MediaResponse move(UUID id, MediaMoveRequest request);

    Page<MediaResponse> search(MediaSearchRequest request, Pageable pageable);

    /** Groups of active media sharing the exact same content checksum. */
    List<MediaDuplicateGroup> findDuplicates();

    /** A time-limited URL for the file, valid for expirySeconds. */
    String generateTemporaryUrl(UUID id, long expirySeconds);
}
