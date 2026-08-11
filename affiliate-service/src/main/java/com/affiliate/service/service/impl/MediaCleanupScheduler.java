package com.affiliate.service.service.impl;

import com.affiliate.service.config.MediaCleanupProperties;
import com.affiliate.service.entity.Media;
import com.affiliate.service.repository.MediaRepository;
import com.affiliate.service.service.FileStorageProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

// Closes the loop on soft delete: once a media item has sat in trash past the
// retention window, this purges the physical file from whichever storage
// backend it actually lives on (not necessarily the currently active one)
// and then removes the row. Restoring a trashed item before this runs is
// still possible - MediaServiceImpl.restore() simply clears the deleted flag.
@Component
@RequiredArgsConstructor
@Slf4j
public class MediaCleanupScheduler {

    private static final int DEFAULT_RETENTION_DAYS = 30;

    private final MediaRepository mediaRepository;
    private final FileStorageProviderFactory fileStorageProviderFactory;
    private final MediaCleanupProperties mediaCleanupProperties;

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void purgeExpiredTrash() {
        int retentionDays = mediaCleanupProperties.retentionDays() != null
                ? mediaCleanupProperties.retentionDays()
                : DEFAULT_RETENTION_DAYS;
        Instant cutoff = Instant.now().minus(retentionDays, ChronoUnit.DAYS);

        List<Media> expired = mediaRepository.findByDeletedTrueAndDeletedAtBefore(cutoff);
        if (expired.isEmpty()) {
            return;
        }

        for (Media media : expired) {
            try {
                FileStorageProvider storage = fileStorageProviderFactory.resolve(media.getStorageProvider());
                storage.delete(media.getStoragePath());
            } catch (RuntimeException ex) {
                // Best-effort: an unreachable/misconfigured backend shouldn't
                // block purging the DB record or the rest of the batch.
                log.warn("Failed to delete stored file for media {} during cleanup: {}", media.getUuid(), ex.getMessage());
            }
        }

        mediaRepository.deleteAll(expired);
        log.info("Media cleanup: purged {} media item(s) that had been in trash for over {} day(s)",
                expired.size(), retentionDays);
    }
}
