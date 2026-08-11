package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.SettingImportItem;
import com.affiliate.service.entity.ApplicationSetting;
import com.affiliate.service.entity.SettingGroup;
import com.affiliate.service.entity.SettingType;
import com.affiliate.service.repository.SettingGroupRepository;
import com.affiliate.service.repository.SettingRepository;
import com.affiliate.service.security.SettingEncryptionService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.Iterator;

// Idempotent: only ever inserts a group/setting that's missing by name/key,
// never touches an existing row. Exists because this project runs with
// spring.flyway.enabled=false locally (see application.yml) - V18's seed
// migration never actually executes in that profile, so without this the
// dev/test database would have zero settings. Safe to leave enabled in an
// environment where Flyway DID seed everything too: every check below is a
// no-op there.
@Component
@RequiredArgsConstructor
@Slf4j
public class DefaultSettingsSeeder implements ApplicationRunner {

    private static final String SEED_RESOURCE = "seed/default-settings.json";

    private final SettingRepository settingRepository;
    private final SettingGroupRepository settingGroupRepository;
    private final SettingEncryptionService encryptionService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Resource resource = new ClassPathResource(SEED_RESOURCE);
        if (!resource.exists()) {
            log.warn("Default settings seed resource '{}' not found on the classpath - skipping seeding", SEED_RESOURCE);
            return;
        }

        JsonNode root;
        try (InputStream inputStream = resource.getInputStream()) {
            root = objectMapper.readTree(inputStream);
        } catch (Exception ex) {
            log.error("Failed to read default settings seed resource '{}' - skipping seeding", SEED_RESOURCE, ex);
            return;
        }

        int groupsCreated = seedGroups(root.path("groups"));
        int settingsCreated = seedSettings(root.path("settings"));

        if (groupsCreated > 0 || settingsCreated > 0) {
            log.info("Default settings seeder: created {} group(s) and {} setting(s) that were missing",
                    groupsCreated, settingsCreated);
        }
    }

    private int seedGroups(JsonNode groupsNode) {
        int created = 0;
        for (JsonNode node : groupsNode) {
            String groupName = node.path("groupName").asText(null);
            if (groupName == null || settingGroupRepository.existsByGroupName(groupName)) {
                continue;
            }
            SettingGroup group = SettingGroup.builder()
                    .groupName(groupName)
                    .description(node.path("description").asText(null))
                    .displayOrder(node.path("displayOrder").asInt(0))
                    .active(true)
                    .build();
            settingGroupRepository.save(group);
            created++;
        }
        return created;
    }

    private int seedSettings(JsonNode settingsNode) {
        int created = 0;
        Iterator<JsonNode> iterator = settingsNode.elements();
        while (iterator.hasNext()) {
            JsonNode node = iterator.next();
            SettingImportItem item = toImportItem(node);

            if (settingRepository.existsBySettingKey(item.settingKey())) {
                continue;
            }

            SettingGroup group = settingGroupRepository.findByGroupName(item.settingGroupName()).orElse(null);
            if (group == null) {
                log.warn("Skipping seed setting '{}': group '{}' not found", item.settingKey(), item.settingGroupName());
                continue;
            }

            boolean encrypted = Boolean.TRUE.equals(item.encrypted());
            ApplicationSetting setting = ApplicationSetting.builder()
                    .settingGroup(group)
                    .settingKey(item.settingKey())
                    .settingLabel(item.settingLabel())
                    .settingValue(encrypted ? encryptionService.encrypt(item.settingValue()) : item.settingValue())
                    .defaultValue(encrypted ? encryptionService.encrypt(item.defaultValue()) : item.defaultValue())
                    .settingType(item.settingType())
                    .required(Boolean.TRUE.equals(item.required()))
                    .editable(item.editable() == null || item.editable())
                    .encrypted(encrypted)
                    .placeholder(item.placeholder())
                    .helpText(item.helpText())
                    .displayOrder(item.displayOrder() != null ? item.displayOrder() : 0)
                    .active(true)
                    .build();
            settingRepository.save(setting);
            created++;
        }
        return created;
    }

    private SettingImportItem toImportItem(JsonNode node) {
        return new SettingImportItem(
                node.path("settingGroupName").asText(null),
                node.path("settingKey").asText(null),
                node.path("settingLabel").asText(null),
                node.path("settingValue").isNull() ? null : node.path("settingValue").asText(null),
                node.path("defaultValue").isNull() ? null : node.path("defaultValue").asText(null),
                SettingType.valueOf(node.path("settingType").asText("TEXT")),
                node.path("required").asBoolean(false),
                node.path("editable").asBoolean(true),
                node.path("encrypted").asBoolean(false),
                node.path("placeholder").isNull() ? null : node.path("placeholder").asText(null),
                node.path("helpText").isNull() ? null : node.path("helpText").asText(null),
                node.path("displayOrder").asInt(0)
        );
    }
}
