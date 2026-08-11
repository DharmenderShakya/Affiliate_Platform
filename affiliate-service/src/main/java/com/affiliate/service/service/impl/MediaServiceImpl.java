package com.affiliate.service.service.impl;

import com.affiliate.service.config.StorageProperties;
import com.affiliate.service.dto.request.MediaMoveRequest;
import com.affiliate.service.dto.request.MediaRenameRequest;
import com.affiliate.service.dto.request.MediaSearchRequest;
import com.affiliate.service.dto.request.MediaUploadRequest;
import com.affiliate.service.dto.response.BulkDeleteResponse;
import com.affiliate.service.dto.response.BulkOperationFailure;
import com.affiliate.service.dto.response.BulkUploadResponse;
import com.affiliate.service.dto.response.MediaDownloadResponse;
import com.affiliate.service.dto.response.MediaDuplicateGroup;
import com.affiliate.service.dto.response.MediaResponse;
import com.affiliate.service.entity.Media;
import com.affiliate.service.entity.MediaFolder;
import com.affiliate.service.entity.MediaModuleType;
import com.affiliate.service.entity.StorageProvider;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.DuplicateMediaException;
import com.affiliate.service.exception.InvalidMediaException;
import com.affiliate.service.exception.MediaFolderNotFoundException;
import com.affiliate.service.exception.MediaNotFoundException;
import com.affiliate.service.exception.MediaStorageException;
import com.affiliate.service.exception.UserNotFoundException;
import com.affiliate.service.mapper.MediaMapper;
import com.affiliate.service.repository.MediaFolderRepository;
import com.affiliate.service.repository.MediaRepository;
import com.affiliate.service.repository.MediaSpecification;
import com.affiliate.service.repository.UserRepository;
import com.affiliate.service.service.FileStorageProvider;
import com.affiliate.service.service.ImageOptimizationService;
import com.affiliate.service.service.MediaService;
import com.affiliate.service.service.OptimizedImage;
import com.affiliate.service.service.StoredFile;
import com.affiliate.service.service.ThumbnailService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MediaServiceImpl implements MediaService {

    // Mirrors the "Supported File Types" list from the media module spec.
    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("jpg", "jpeg", "png", "webp", "svg", "pdf", "docx", "xlsx", "mp4");
    private static final int THUMBNAIL_MAX_DIMENSION = 300;

    private final MediaRepository mediaRepository;
    private final MediaFolderRepository mediaFolderRepository;
    private final UserRepository userRepository;
    private final FileStorageProviderFactory fileStorageProviderFactory;
    private final StorageProperties storageProperties;
    private final MediaMapper mediaMapper;
    private final ImageOptimizationService imageOptimizationService;
    private final ThumbnailService thumbnailService;

    @Override
    public MediaResponse upload(MultipartFile file, MediaUploadRequest request, UUID uploadedByUserId) {
        return mediaMapper.toResponse(uploadInternal(file, request, uploadedByUserId));
    }

    @Override
    public List<MediaResponse> uploadMultiple(List<MultipartFile> files, MediaUploadRequest request,
                                               UUID uploadedByUserId) {
        if (files == null || files.isEmpty()) {
            throw new InvalidMediaException("At least one file is required");
        }
        return files.stream()
                .map(file -> mediaMapper.toResponse(uploadInternal(file, request, uploadedByUserId)))
                .toList();
    }

    // Best-effort: unlike uploadMultiple, a bad/duplicate file is recorded as
    // a failure and the rest of the batch still proceeds. Each iteration's
    // duplicate check sees earlier successes in the same batch too (Hibernate
    // auto-flushes pending inserts before the next SELECT), so uploading the
    // same file twice in one batch correctly flags the second as a duplicate.
    @Override
    public BulkUploadResponse bulkUpload(List<MultipartFile> files, MediaUploadRequest request, UUID uploadedByUserId) {
        if (files == null || files.isEmpty()) {
            throw new InvalidMediaException("At least one file is required");
        }

        List<MediaResponse> succeeded = new ArrayList<>();
        List<BulkOperationFailure> failed = new ArrayList<>();
        for (MultipartFile file : files) {
            String label = file != null && file.getOriginalFilename() != null ? file.getOriginalFilename() : "unknown";
            try {
                succeeded.add(mediaMapper.toResponse(uploadInternal(file, request, uploadedByUserId)));
            } catch (RuntimeException ex) {
                failed.add(new BulkOperationFailure(label, ex.getMessage()));
            }
        }
        return new BulkUploadResponse(succeeded, failed);
    }

    @Override
    @Transactional(readOnly = true)
    public MediaDownloadResponse download(UUID id) {
        Media media = findByUuidOrThrow(id);
        FileStorageProvider storage = fileStorageProviderFactory.resolve(media.getStorageProvider());
        InputStream content = storage.retrieve(media.getStoragePath());
        return new MediaDownloadResponse(content, media.getOriginalFileName(), media.getMimeType(), media.getFileSize());
    }

    @Override
    @Transactional(readOnly = true)
    public MediaResponse getById(UUID id) {
        return mediaMapper.toResponse(findByUuidOrThrow(id));
    }

    // Soft delete only - the physical file is left in storage so restore()
    // can bring it back. MediaCleanupScheduler purges both the file and the
    // row once deletedAt is older than the configured retention window.
    @Override
    public void delete(UUID id) {
        Media media = findByUuidOrThrow(id);
        media.setDeleted(true);
        media.setActive(false);
        media.setDeletedAt(Instant.now());
        mediaRepository.save(media);
    }

    // Best-effort: an id that doesn't exist (or any other failure) is
    // reported without aborting the rest of the batch.
    @Override
    public BulkDeleteResponse bulkDelete(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new InvalidMediaException("At least one id is required");
        }

        List<UUID> deleted = new ArrayList<>();
        List<BulkOperationFailure> failed = new ArrayList<>();
        for (UUID id : ids) {
            try {
                delete(id);
                deleted.add(id);
            } catch (RuntimeException ex) {
                failed.add(new BulkOperationFailure(id.toString(), ex.getMessage()));
            }
        }
        return new BulkDeleteResponse(deleted, failed);
    }

    @Override
    public MediaResponse restore(UUID id) {
        Media media = findByUuidOrThrow(id);
        media.setDeleted(false);
        media.setActive(true);
        media.setDeletedAt(null);
        return mediaMapper.toResponse(mediaRepository.save(media));
    }

    // Only the display name changes - the generated fileName/storagePath the
    // file actually lives at never does, so no storage move is needed.
    @Override
    public MediaResponse rename(UUID id, MediaRenameRequest request) {
        Media media = findByUuidOrThrow(id);
        media.setOriginalFileName(request.originalFileName().trim());
        return mediaMapper.toResponse(mediaRepository.save(media));
    }

    // Moves the record between folders only - the underlying storage key
    // (storagePath) is folder-agnostic (see buildStoragePath), so nothing
    // needs to move in the storage backend itself.
    @Override
    public MediaResponse move(UUID id, MediaMoveRequest request) {
        Media media = findByUuidOrThrow(id);
        media.setFolder(resolveFolder(request.folderId()));
        return mediaMapper.toResponse(mediaRepository.save(media));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MediaResponse> search(MediaSearchRequest request, Pageable pageable) {
        Specification<Media> spec = MediaSpecification.fromCriteria(request);
        return mediaRepository.findAll(spec, pageable).map(mediaMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MediaDuplicateGroup> findDuplicates() {
        List<MediaDuplicateGroup> groups = new ArrayList<>();
        for (String checksum : mediaRepository.findDuplicateChecksums()) {
            List<MediaResponse> items = mediaRepository.findByChecksumOrderByCreatedAtAsc(checksum).stream()
                    .filter(media -> !media.isDeleted())
                    .map(mediaMapper::toResponse)
                    .toList();
            if (items.size() > 1) {
                groups.add(new MediaDuplicateGroup(checksum, items));
            }
        }
        return groups;
    }

    @Override
    @Transactional(readOnly = true)
    public String generateTemporaryUrl(UUID id, long expirySeconds) {
        Media media = findByUuidOrThrow(id);
        FileStorageProvider storage = fileStorageProviderFactory.resolve(media.getStorageProvider());
        return storage.generateTemporaryUrl(media.getStoragePath(), expirySeconds);
    }

    private Media uploadInternal(MultipartFile file, MediaUploadRequest request, UUID uploadedByUserId) {
        if (file == null || file.isEmpty()) {
            throw new InvalidMediaException("Uploaded file is empty");
        }

        String originalFileName = file.getOriginalFilename() != null && !file.getOriginalFilename().isBlank()
                ? file.getOriginalFilename()
                : "file";
        String extension = extractExtension(originalFileName);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new InvalidMediaException("File type '" + extension + "' is not allowed. Supported types: "
                    + String.join(", ", ALLOWED_EXTENSIONS));
        }
        String mimeType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException ex) {
            throw new MediaStorageException("Failed to read uploaded file content", ex);
        }

        // Duplicate File Detection: fail fast on the checksum before any
        // storage I/O happens for this upload.
        String checksum = computeChecksum(content);
        mediaRepository.findFirstByChecksumAndDeletedFalse(checksum).ifPresent(existing -> {
            throw new DuplicateMediaException(existing.getUuid());
        });

        MediaFolder folder = resolveFolder(request != null ? request.folderId() : null);
        MediaModuleType moduleType = request != null && request.moduleType() != null
                ? request.moduleType()
                : MediaModuleType.GENERAL;
        UUID referenceId = request != null ? request.referenceId() : null;
        User uploadedBy = uploadedByUserId != null ? findUserOrThrow(uploadedByUserId) : null;

        OptimizedImage optimized = imageOptimizationService.optimize(content, extension);

        UUID mediaUuid = UUID.randomUUID();
        String storedFileName = extension.isBlank() ? mediaUuid.toString() : mediaUuid + "." + extension;
        String storagePath = buildStoragePath(moduleType, storedFileName);

        StorageProvider activeProvider = resolveActiveProvider();
        FileStorageProvider storage = fileStorageProviderFactory.resolve(activeProvider);
        StoredFile stored = storage.store(storagePath, optimized.content(), mimeType);

        // Thumbnail is generated from the original bytes (not the already-
        // optimized copy) to avoid compounding JPEG compression artifacts.
        String thumbnailUrl = null;
        if (optimized.width() != null) {
            byte[] thumbnailBytes = thumbnailService.generateThumbnail(content, THUMBNAIL_MAX_DIMENSION);
            String thumbnailPath = buildThumbnailStoragePath(moduleType, mediaUuid);
            StoredFile storedThumbnail = storage.store(thumbnailPath, thumbnailBytes, "image/jpeg");
            thumbnailUrl = storedThumbnail.publicUrl();
        }

        Media media = Media.builder()
                .uuid(mediaUuid)
                .fileName(storedFileName)
                .originalFileName(originalFileName)
                .fileExtension(extension)
                .mimeType(mimeType)
                .fileSize(optimized.content().length)
                .checksum(checksum)
                .storageProvider(activeProvider)
                .storagePath(stored.storagePath())
                .publicUrl(stored.publicUrl())
                .thumbnailUrl(thumbnailUrl)
                .moduleType(moduleType)
                .referenceId(referenceId)
                .folder(folder)
                .width(optimized.width())
                .height(optimized.height())
                .active(true)
                .deleted(false)
                .uploadedBy(uploadedBy)
                .uploadedAt(Instant.now())
                .build();

        return mediaRepository.save(media);
    }

    private String computeChecksum(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(content));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }

    private StorageProvider resolveActiveProvider() {
        return storageProperties.activeProvider() != null ? storageProperties.activeProvider() : StorageProvider.LOCAL;
    }

    private String buildStoragePath(MediaModuleType moduleType, String storedFileName) {
        return moduleType.name().toLowerCase() + "/" + storedFileName;
    }

    private String buildThumbnailStoragePath(MediaModuleType moduleType, UUID mediaUuid) {
        return moduleType.name().toLowerCase() + "/thumbnails/" + mediaUuid + ".jpg";
    }

    private String extractExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dotIndex + 1).toLowerCase();
    }

    private MediaFolder resolveFolder(Long folderId) {
        if (folderId == null) {
            return null;
        }
        return mediaFolderRepository.findById(folderId)
                .orElseThrow(() -> new MediaFolderNotFoundException(folderId));
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private Media findByUuidOrThrow(UUID id) {
        return mediaRepository.findByUuid(id)
                .orElseThrow(() -> new MediaNotFoundException(id));
    }
}
