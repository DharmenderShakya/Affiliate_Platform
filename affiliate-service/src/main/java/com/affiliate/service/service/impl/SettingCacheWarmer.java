package com.affiliate.service.service.impl;

import com.affiliate.service.entity.ApplicationSetting;
import com.affiliate.service.repository.SettingRepository;
import com.affiliate.service.service.SettingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Pre-warms the settings cache once, right after startup, so the first real
// request for any setting is already a cache hit instead of paying a cold-DB
// read. ApplicationReadyEvent (not a bean-init callback) so this runs after
// the whole context - including Flyway/JPA - is fully up.
@Component
@RequiredArgsConstructor
@Slf4j
public class SettingCacheWarmer {

    private final SettingRepository settingRepository;
    private final SettingService settingService;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional(readOnly = true)
    public void warmCacheOnStartup() {
        int warmed = 0;
        for (ApplicationSetting setting : settingRepository.findByActiveTrueOrderByDisplayOrderAsc()) {
            settingService.getSettingValue(setting.getSettingKey());
            warmed++;
        }
        log.info("Settings cache warmed with {} value(s) on startup", warmed);
    }
}
