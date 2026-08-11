package com.affiliate.service.service;

import com.affiliate.service.dto.response.SettingImportResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * File-shaped import/export/backup for settings. JSON/Excel export/import
 * reuse SettingService's existing validation/encryption/upsert logic (they
 * just (de)serialize the same portable shape as SettingExportItem/
 * SettingImportItem to/from bytes). Backup is different on purpose: it
 * preserves raw stored values (ciphertext included) for exact restoration of
 * this system, rather than a shareable, secret-free snapshot.
 */
public interface SettingFileService {

    byte[] exportAsJson();

    SettingImportResponse importFromJson(MultipartFile file, UUID importedByUserId);

    byte[] exportAsExcel();

    SettingImportResponse importFromExcel(MultipartFile file, UUID importedByUserId);

    /** Full-fidelity snapshot (including encrypted ciphertext) for disaster recovery of this system. */
    byte[] createBackup();

    /** Restores a backup produced by createBackup() - values are written as-is, never re-encrypted. */
    SettingImportResponse restoreBackup(MultipartFile file, UUID restoredByUserId);
}
