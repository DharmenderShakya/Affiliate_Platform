package com.affiliate.service.repository;

import com.affiliate.service.entity.SettingAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SettingAuditLogRepository extends JpaRepository<SettingAuditLog, UUID> {

    Page<SettingAuditLog> findBySettingKeyOrderByCreatedAtDesc(String settingKey, Pageable pageable);

    Page<SettingAuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
