package com.affiliate.service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

// Uses a surrogate BIGINT id (fast internal joins) plus a separate public
// uuid, so externally-facing URLs/APIs (GET /api/media/{id}, etc.) never
// expose sequential ids. referenceId deliberately has no foreign key - like
// SeoMetadata.entityId, it points at different tables depending on
// moduleType, so referential integrity there is enforced in the application
// (service) layer instead.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "media", uniqueConstraints = @UniqueConstraint(name = "uk_media_uuid", columnNames = "uuid"))
public class Media {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @Builder.Default
    @Column(name = "uuid", nullable = false, updatable = false)
    private UUID uuid = UUID.randomUUID();

    // Basic
    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "file_extension", nullable = false, length = 20)
    private String fileExtension;

    @Column(name = "mime_type", nullable = false, length = 150)
    private String mimeType;

    @Column(name = "file_size", nullable = false)
    private long fileSize;

    // SHA-256 (hex) of the original uploaded bytes - supports Duplicate File
    // Detection via an indexed lookup instead of re-hashing every stored file.
    @Column(name = "checksum", length = 64)
    private String checksum;

    // Storage
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "storage_provider", nullable = false, length = 20)
    private StorageProvider storageProvider = StorageProvider.LOCAL;

    @Column(name = "storage_path", nullable = false, length = 1000)
    private String storagePath;

    @Column(name = "public_url", length = 1000)
    private String publicUrl;

    @Column(name = "thumbnail_url", length = 1000)
    private String thumbnailUrl;

    // Classification
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "module_type", nullable = false, length = 30)
    private MediaModuleType moduleType = MediaModuleType.GENERAL;

    @Column(name = "reference_id")
    private UUID referenceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "folder_id")
    private MediaFolder folder;

    // Image information
    @Column(name = "width")
    private Integer width;

    @Column(name = "height")
    private Integer height;

    // Status
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Builder.Default
    @Column(name = "is_deleted", nullable = false)
    private boolean deleted = false;

    // Set when deleted is flipped to true, cleared on restore - independent
    // of updatedAt (an unrelated rename/move on a deleted row would otherwise
    // reset it), so MediaCleanupScheduler can compute trash retention reliably.
    @Column(name = "deleted_at")
    private Instant deletedAt;

    // Audit
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    @Column(name = "uploaded_at", nullable = false)
    private Instant uploadedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Media media)) return false;
        return uuid != null && uuid.equals(media.uuid);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Media{id=%s, uuid=%s, fileName=%s, moduleType=%s}".formatted(id, uuid, fileName, moduleType);
    }
}
