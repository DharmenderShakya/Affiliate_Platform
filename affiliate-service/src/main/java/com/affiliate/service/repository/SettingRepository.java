package com.affiliate.service.repository;

import com.affiliate.service.entity.ApplicationSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Named SettingRepository (not ApplicationSettingRepository) to match the
// spec's explicit naming, even though it manages the ApplicationSetting entity.
public interface SettingRepository extends JpaRepository<ApplicationSetting, Long>, JpaSpecificationExecutor<ApplicationSetting> {

    Optional<ApplicationSetting> findByUuid(UUID uuid);

    boolean existsByUuid(UUID uuid);

    Optional<ApplicationSetting> findBySettingKey(String settingKey);

    boolean existsBySettingKey(String settingKey);

    List<ApplicationSetting> findBySettingGroupIdOrderByDisplayOrderAsc(Long settingGroupId);

    boolean existsBySettingGroupId(Long settingGroupId);

    List<ApplicationSetting> findByActiveTrueOrderByDisplayOrderAsc();
}
