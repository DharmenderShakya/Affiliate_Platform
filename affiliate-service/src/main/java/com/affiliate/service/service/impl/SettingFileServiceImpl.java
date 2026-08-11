package com.affiliate.service.service.impl;

import com.affiliate.service.config.CacheConfig;
import com.affiliate.service.dto.request.SettingImportItem;
import com.affiliate.service.dto.request.SettingImportRequest;
import com.affiliate.service.dto.response.BulkOperationFailure;
import com.affiliate.service.dto.response.SettingBackupItem;
import com.affiliate.service.dto.response.SettingBackupManifest;
import com.affiliate.service.dto.response.SettingExportItem;
import com.affiliate.service.dto.response.SettingImportResponse;
import com.affiliate.service.dto.response.SettingResponse;
import com.affiliate.service.entity.ApplicationSetting;
import com.affiliate.service.entity.SettingAuditAction;
import com.affiliate.service.entity.SettingAuditLog;
import com.affiliate.service.entity.SettingGroup;
import com.affiliate.service.entity.SettingType;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.InvalidSettingException;
import com.affiliate.service.exception.UserNotFoundException;
import com.affiliate.service.mapper.SettingMapper;
import com.affiliate.service.repository.SettingAuditLogRepository;
import com.affiliate.service.repository.SettingGroupRepository;
import com.affiliate.service.repository.SettingRepository;
import com.affiliate.service.repository.UserRepository;
import com.affiliate.service.service.SettingFileService;
import com.affiliate.service.service.SettingService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SettingFileServiceImpl implements SettingFileService {

    private static final String[] COLUMNS = {"Group", "Key", "Label", "Value", "Default Value", "Type",
            "Required", "Editable", "Encrypted", "Placeholder", "Help Text", "Display Order"};
    private static final int COLUMN_WIDTH = 20 * 256;

    private final SettingService settingService;
    private final SettingRepository settingRepository;
    private final SettingGroupRepository settingGroupRepository;
    private final SettingAuditLogRepository settingAuditLogRepository;
    private final UserRepository userRepository;
    private final SettingMapper settingMapper;
    private final CacheManager cacheManager;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public byte[] exportAsJson() {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(settingService.exportSettings());
        } catch (JsonProcessingException ex) {
            throw new InvalidSettingException("Failed to serialize settings to JSON: " + ex.getMessage());
        }
    }

    @Override
    public SettingImportResponse importFromJson(MultipartFile file, UUID importedByUserId) {
        requireNonEmpty(file);
        try {
            List<SettingImportItem> items = objectMapper.readValue(file.getBytes(),
                    new TypeReference<List<SettingImportItem>>() { });
            return settingService.importSettings(new SettingImportRequest(items), importedByUserId);
        } catch (IOException ex) {
            throw new InvalidSettingException("Failed to parse settings JSON file: " + ex.getMessage());
        }
    }

    // Fixed column widths (not Sheet.autoSizeColumn) - autosizing needs AWT
    // font metrics, which aren't reliably available in minimal/headless
    // container images; a fixed width has no such runtime dependency.
    @Override
    @Transactional(readOnly = true)
    public byte[] exportAsExcel() {
        List<SettingExportItem> items = settingService.exportSettings();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Settings");
            Row header = sheet.createRow(0);
            for (int i = 0; i < COLUMNS.length; i++) {
                header.createCell(i).setCellValue(COLUMNS[i]);
                sheet.setColumnWidth(i, COLUMN_WIDTH);
            }

            int rowIndex = 1;
            for (SettingExportItem item : items) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(nullToEmpty(item.settingGroupName()));
                row.createCell(1).setCellValue(item.settingKey());
                row.createCell(2).setCellValue(item.settingLabel());
                row.createCell(3).setCellValue(nullToEmpty(item.settingValue()));
                row.createCell(4).setCellValue(nullToEmpty(item.defaultValue()));
                row.createCell(5).setCellValue(item.settingType().name());
                row.createCell(6).setCellValue(item.required());
                row.createCell(7).setCellValue(item.editable());
                row.createCell(8).setCellValue(item.encrypted());
                row.createCell(9).setCellValue(nullToEmpty(item.placeholder()));
                row.createCell(10).setCellValue(nullToEmpty(item.helpText()));
                row.createCell(11).setCellValue(item.displayOrder());
            }

            workbook.write(output);
            return output.toByteArray();
        } catch (IOException ex) {
            throw new InvalidSettingException("Failed to build settings Excel export: " + ex.getMessage());
        }
    }

    @Override
    public SettingImportResponse importFromExcel(MultipartFile file, UUID importedByUserId) {
        requireNonEmpty(file);
        DataFormatter formatter = new DataFormatter();
        List<SettingImportItem> items = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream(); Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isBlank(cellText(row, 1, formatter))) {
                    continue;
                }

                String groupName = cellText(row, 0, formatter);
                String key = cellText(row, 1, formatter);
                String label = cellText(row, 2, formatter);
                String value = blankToNull(cellText(row, 3, formatter));
                String defaultValue = blankToNull(cellText(row, 4, formatter));
                SettingType type = SettingType.valueOf(cellText(row, 5, formatter).toUpperCase());
                boolean required = Boolean.parseBoolean(cellText(row, 6, formatter));
                boolean editable = Boolean.parseBoolean(cellText(row, 7, formatter));
                boolean encrypted = Boolean.parseBoolean(cellText(row, 8, formatter));
                String placeholder = blankToNull(cellText(row, 9, formatter));
                String helpText = blankToNull(cellText(row, 10, formatter));
                int displayOrder = parseIntSafe(cellText(row, 11, formatter));

                items.add(new SettingImportItem(groupName, key, label, value, defaultValue, type,
                        required, editable, encrypted, placeholder, helpText, displayOrder));
            }
        } catch (IOException ex) {
            throw new InvalidSettingException("Failed to parse settings Excel file: " + ex.getMessage());
        }

        return settingService.importSettings(new SettingImportRequest(items), importedByUserId);
    }

    // Preserves raw stored values (ciphertext, if encrypted) - a backup is
    // for restoring THIS system with THIS encryption key, not for sharing,
    // so unlike exportSettings() nothing is nulled/masked here.
    @Override
    @Transactional(readOnly = true)
    public byte[] createBackup() {
        List<SettingBackupItem> items = settingRepository.findAll().stream()
                .map(setting -> new SettingBackupItem(
                        setting.getSettingGroup() != null ? setting.getSettingGroup().getGroupName() : null,
                        setting.getSettingKey(),
                        setting.getSettingLabel(),
                        setting.getSettingValue(),
                        setting.getDefaultValue(),
                        setting.getSettingType(),
                        setting.isRequired(),
                        setting.isEditable(),
                        setting.isEncrypted(),
                        setting.getPlaceholder(),
                        setting.getHelpText(),
                        setting.getDisplayOrder()
                ))
                .toList();

        SettingBackupManifest manifest = new SettingBackupManifest(Instant.now(), items.size(), items);
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(manifest);
        } catch (JsonProcessingException ex) {
            throw new InvalidSettingException("Failed to serialize settings backup: " + ex.getMessage());
        }
    }

    // Values are written exactly as stored in the backup - never re-encrypted
    // - since they're already ciphertext (produced by createBackup with the
    // same encryption key). Running them through encrypt() again would
    // double-encrypt and corrupt them.
    @Override
    public SettingImportResponse restoreBackup(MultipartFile file, UUID restoredByUserId) {
        requireNonEmpty(file);
        SettingBackupManifest manifest;
        try {
            manifest = objectMapper.readValue(file.getBytes(), SettingBackupManifest.class);
        } catch (IOException ex) {
            throw new InvalidSettingException("Failed to parse settings backup file: " + ex.getMessage());
        }

        User restoredBy = restoredByUserId != null ? findUserOrThrow(restoredByUserId) : null;
        List<SettingResponse> restored = new ArrayList<>();
        List<BulkOperationFailure> failed = new ArrayList<>();

        for (SettingBackupItem item : manifest.settings()) {
            try {
                SettingGroup group = resolveOrCreateGroup(item.settingGroupName());
                ApplicationSetting existing = settingRepository.findBySettingKey(item.settingKey()).orElse(null);
                String oldValue = existing != null ? existing.getSettingValue() : null;

                ApplicationSetting setting = existing != null ? existing : ApplicationSetting.builder()
                        .settingKey(item.settingKey().trim())
                        .createdBy(restoredBy)
                        .build();

                setting.setSettingGroup(group);
                setting.setSettingLabel(item.settingLabel());
                setting.setSettingValue(item.settingValue());
                setting.setDefaultValue(item.defaultValue());
                setting.setSettingType(item.settingType());
                setting.setRequired(item.required());
                setting.setEditable(item.editable());
                setting.setEncrypted(item.encrypted());
                setting.setPlaceholder(item.placeholder());
                setting.setHelpText(item.helpText());
                setting.setDisplayOrder(item.displayOrder());
                setting.setActive(true);
                setting.setUpdatedBy(restoredBy);

                ApplicationSetting saved = settingRepository.save(setting);
                evictCache(saved.getSettingKey());
                recordAudit(saved.getSettingKey(),
                        item.encrypted() ? maskIfPresent(oldValue) : oldValue,
                        item.encrypted() ? maskIfPresent(item.settingValue()) : item.settingValue(),
                        restoredBy);
                restored.add(settingMapper.toResponse(saved));
            } catch (RuntimeException ex) {
                failed.add(new BulkOperationFailure(item.settingKey(), ex.getMessage()));
            }
        }

        return new SettingImportResponse(restored, failed);
    }

    private void recordAudit(String settingKey, String oldValue, String newValue, User changedBy) {
        SettingAuditLog auditLog = SettingAuditLog.builder()
                .settingKey(settingKey)
                .action(SettingAuditAction.RESTORE)
                .oldValue(oldValue)
                .newValue(newValue)
                .changedBy(changedBy)
                .build();
        settingAuditLogRepository.save(auditLog);
    }

    private String maskIfPresent(String value) {
        return value != null && !value.isBlank() ? "********" : value;
    }

    private SettingGroup resolveOrCreateGroup(String groupName) {
        return settingGroupRepository.findByGroupName(groupName)
                .orElseGet(() -> {
                    int nextOrder = settingGroupRepository.findAllByOrderByDisplayOrderAsc().size() + 1;
                    SettingGroup newGroup = SettingGroup.builder()
                            .groupName(groupName.trim())
                            .displayOrder(nextOrder)
                            .active(true)
                            .build();
                    return settingGroupRepository.save(newGroup);
                });
    }

    private void evictCache(String settingKey) {
        Cache cache = cacheManager.getCache(CacheConfig.SETTINGS_CACHE);
        if (cache != null) {
            cache.evict(settingKey);
        }
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private void requireNonEmpty(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidSettingException("Uploaded file is empty");
        }
    }

    private String cellText(Row row, int columnIndex, DataFormatter formatter) {
        Cell cell = row.getCell(columnIndex);
        return cell != null ? formatter.formatCellValue(cell).trim() : "";
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String blankToNull(String value) {
        return isBlank(value) ? null : value;
    }

    private String nullToEmpty(String value) {
        return value != null ? value : "";
    }

    private int parseIntSafe(String value) {
        if (isBlank(value)) {
            return 0;
        }
        try {
            return (int) Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
