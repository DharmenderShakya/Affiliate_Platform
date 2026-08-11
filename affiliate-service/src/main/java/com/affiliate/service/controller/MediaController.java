package com.affiliate.service.controller;

import com.affiliate.service.dto.request.MediaMoveRequest;
import com.affiliate.service.dto.request.MediaRenameRequest;
import com.affiliate.service.dto.request.MediaSearchRequest;
import com.affiliate.service.dto.request.MediaUploadRequest;
import com.affiliate.service.dto.response.MediaDownloadResponse;
import com.affiliate.service.dto.response.MediaResponse;
import com.affiliate.service.entity.MediaModuleType;
import com.affiliate.service.entity.MediaType;
import com.affiliate.service.entity.StorageProvider;
import com.affiliate.service.security.UserPrincipal;
import com.affiliate.service.service.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/media")
@RequiredArgsConstructor
@Tag(name = "Media", description = "Media library: file upload (single/multiple), download, soft delete/restore, "
        + "rename, move, and search/pagination over uploaded images/documents/videos. Storage backend (local disk, "
        + "S3, Azure Blob, GCS) is resolved transparently per the active StorageProvider strategy.")
public class MediaController {

    private final MediaService mediaService;

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CONTENT_MANAGER', 'MEDIA_MANAGER', 'EDITOR')")
    @Operation(summary = "Upload a single file",
            description = "Accepts one multipart file plus optional classification metadata. Images (JPG/JPEG/PNG) "
                    + "are automatically compressed, measured, and get a generated thumbnail; other supported types "
                    + "(WEBP, SVG, PDF, DOCX, XLSX, MP4) are stored as-is. The file is written through whichever "
                    + "StorageProvider is currently active (storage.active-provider).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "File uploaded"),
            @ApiResponse(responseCode = "400", description = "File missing/empty, file type not allowed, or file exceeds the maximum upload size"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "folderId does not reference an existing folder"),
            @ApiResponse(responseCode = "502", description = "The active storage backend rejected or failed the upload")
    })
    public ResponseEntity<MediaResponse> upload(
            @Parameter(description = "File content", required = true) @RequestParam("file") MultipartFile file,
            @Parameter(description = "Entity type this upload belongs to (defaults to GENERAL if omitted)")
            @RequestParam(required = false) MediaModuleType moduleType,
            @Parameter(description = "Id of the entity this upload belongs to") @RequestParam(required = false) UUID referenceId,
            @Parameter(description = "Destination folder id (root if omitted)") @RequestParam(required = false) Long folderId,
            @AuthenticationPrincipal UserPrincipal principal) {
        MediaUploadRequest request = new MediaUploadRequest(moduleType, referenceId, folderId);
        MediaResponse response = mediaService.upload(file, request, principal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping(value = "/upload/multiple", consumes = "multipart/form-data")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CONTENT_MANAGER', 'MEDIA_MANAGER', 'EDITOR')")
    @Operation(summary = "Upload multiple files",
            description = "Same processing as single upload (compression/thumbnailing for supported image types), "
                    + "applied to each file. The same classification metadata (moduleType/referenceId/folderId) is "
                    + "applied to every file in the batch.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Files uploaded"),
            @ApiResponse(responseCode = "400", description = "No files given, a file is empty, a file type is not allowed, or a file exceeds the maximum upload size"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "folderId does not reference an existing folder"),
            @ApiResponse(responseCode = "502", description = "The active storage backend rejected or failed an upload")
    })
    public ResponseEntity<List<MediaResponse>> uploadMultiple(
            @Parameter(description = "File contents", required = true) @RequestParam("files") List<MultipartFile> files,
            @Parameter(description = "Entity type this upload belongs to (defaults to GENERAL if omitted)")
            @RequestParam(required = false) MediaModuleType moduleType,
            @Parameter(description = "Id of the entity this upload belongs to") @RequestParam(required = false) UUID referenceId,
            @Parameter(description = "Destination folder id (root if omitted)") @RequestParam(required = false) Long folderId,
            @AuthenticationPrincipal UserPrincipal principal) {
        MediaUploadRequest request = new MediaUploadRequest(moduleType, referenceId, folderId);
        List<MediaResponse> response = mediaService.uploadMultiple(files, request, principal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CONTENT_MANAGER', 'MEDIA_MANAGER', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get media metadata by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Media found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Media not found")
    })
    public ResponseEntity<MediaResponse> getById(@Parameter(description = "Media id") @PathVariable UUID id) {
        return ResponseEntity.ok(mediaService.getById(id));
    }

    @GetMapping("/download/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CONTENT_MANAGER', 'MEDIA_MANAGER', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Download a file's content",
            description = "Streams the file from whichever storage backend it was actually uploaded to "
                    + "(the media's own storageProvider - not necessarily the currently active one).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "File content streamed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Media not found"),
            @ApiResponse(responseCode = "502", description = "The storage backend failed to return the file")
    })
    public ResponseEntity<Resource> download(@Parameter(description = "Media id") @PathVariable UUID id) {
        MediaDownloadResponse download = mediaService.download(id);
        String encodedFileName = URLEncoder.encode(download.fileName(), StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, download.mimeType())
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(download.fileSize()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                .body(new InputStreamResource(download.content()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CONTENT_MANAGER', 'MEDIA_MANAGER')")
    @Operation(summary = "Delete media", description = "Soft delete only - marks the record deleted/inactive. The "
            + "underlying file is left in storage so it can be brought back with POST /media/{id}/restore.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Media deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Media not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Media id") @PathVariable UUID id) {
        mediaService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/restore")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CONTENT_MANAGER', 'MEDIA_MANAGER')")
    @Operation(summary = "Restore a soft-deleted media item")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Media restored"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Media not found")
    })
    public ResponseEntity<MediaResponse> restore(@Parameter(description = "Media id") @PathVariable UUID id) {
        return ResponseEntity.ok(mediaService.restore(id));
    }

    @PatchMapping("/{id}/rename")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CONTENT_MANAGER', 'MEDIA_MANAGER')")
    @Operation(summary = "Rename media",
            description = "Changes only the display name (originalFileName). The generated storage key the file "
                    + "actually lives at never changes, so this never touches the storage backend.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Media renamed"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Media not found")
    })
    public ResponseEntity<MediaResponse> rename(@Parameter(description = "Media id") @PathVariable UUID id,
                                                 @Valid @RequestBody MediaRenameRequest request) {
        return ResponseEntity.ok(mediaService.rename(id, request));
    }

    @PatchMapping("/{id}/move")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CONTENT_MANAGER', 'MEDIA_MANAGER')")
    @Operation(summary = "Move media to a different folder",
            description = "Reassigns the folder only (omit folderId, or send null, to move to the root). The "
                    + "storage key is folder-agnostic, so this never touches the storage backend.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Media moved"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Media or destination folder not found")
    })
    public ResponseEntity<MediaResponse> move(@Parameter(description = "Media id") @PathVariable UUID id,
                                               @Valid @RequestBody MediaMoveRequest request) {
        return ResponseEntity.ok(mediaService.move(id, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CONTENT_MANAGER', 'MEDIA_MANAGER', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List media", description = "Unfiltered, paginated listing of every media record. Use "
            + "GET /media/search for keyword/criteria filtering.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Media returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<MediaResponse>> list(@PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        MediaSearchRequest criteria = new MediaSearchRequest(null, null, null, null, null, null, null, null);
        return ResponseEntity.ok(mediaService.search(criteria, pageable));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CONTENT_MANAGER', 'MEDIA_MANAGER', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Search/filter media",
            description = "Paginated, filterable listing. All filters are optional and combine; keyword matches "
                    + "originalFileName/fileName. mediaType filters by broad category (IMAGE/DOCUMENT/VIDEO), "
                    + "mapped from fileExtension.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Media returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<MediaResponse>> search(
            @Parameter(description = "Free-text keyword matched against the file name") @RequestParam(required = false) String keyword,
            @Parameter(description = "Filter by entity type") @RequestParam(required = false) MediaModuleType moduleType,
            @Parameter(description = "Filter by linked entity id") @RequestParam(required = false) UUID referenceId,
            @Parameter(description = "Filter by folder id") @RequestParam(required = false) Long folderId,
            @Parameter(description = "Filter by broad file category") @RequestParam(required = false) MediaType mediaType,
            @Parameter(description = "Filter by active state") @RequestParam(required = false) Boolean active,
            @Parameter(description = "Filter by deleted (trash) state") @RequestParam(required = false) Boolean deleted,
            @Parameter(description = "Filter by storage backend") @RequestParam(required = false) StorageProvider storageProvider,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        MediaSearchRequest criteria = new MediaSearchRequest(
                keyword, moduleType, referenceId, folderId, mediaType, active, deleted, storageProvider);
        return ResponseEntity.ok(mediaService.search(criteria, pageable));
    }
}
