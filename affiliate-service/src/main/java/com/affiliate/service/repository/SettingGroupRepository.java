package com.affiliate.service.repository;

import com.affiliate.service.entity.SettingGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SettingGroupRepository extends JpaRepository<SettingGroup, Long> {

    Optional<SettingGroup> findByUuid(UUID uuid);

    boolean existsByUuid(UUID uuid);

    Optional<SettingGroup> findByGroupName(String groupName);

    boolean existsByGroupName(String groupName);

    List<SettingGroup> findAllByOrderByDisplayOrderAsc();

    List<SettingGroup> findByActiveTrueOrderByDisplayOrderAsc();
}
