package com.affiliate.service.service.impl;

import com.affiliate.service.dto.response.StorageCountAndSize;
import com.affiliate.service.dto.response.StorageUsageResponse;
import com.affiliate.service.repository.MediaRepository;
import com.affiliate.service.service.StorageStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

// Every figure comes from a database-side COUNT/SUM aggregate query
// (MediaRepository) rather than loading the whole media table into
// application memory, so this stays cheap regardless of library size.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StorageStatisticsServiceImpl implements StorageStatisticsService {

    private final MediaRepository mediaRepository;

    @Override
    public StorageUsageResponse getStorageUsage() {
        StorageCountAndSize active = mediaRepository.getActiveUsage();
        StorageCountAndSize deleted = mediaRepository.getDeletedUsage();

        return new StorageUsageResponse(
                active.count(),
                active.totalBytes(),
                deleted.count(),
                deleted.totalBytes(),
                mediaRepository.getActiveUsageByModuleType(),
                mediaRepository.getActiveUsageByStorageProvider(),
                Instant.now()
        );
    }
}
