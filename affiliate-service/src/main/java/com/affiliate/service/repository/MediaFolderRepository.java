package com.affiliate.service.repository;

import com.affiliate.service.entity.MediaFolder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MediaFolderRepository extends JpaRepository<MediaFolder, Long> {

    Optional<MediaFolder> findByUuid(UUID uuid);

    boolean existsByUuid(UUID uuid);

    Optional<MediaFolder> findByFolderPath(String folderPath);

    boolean existsByFolderPath(String folderPath);

    List<MediaFolder> findByParentFolderIsNullOrderByFolderNameAsc();

    List<MediaFolder> findByParentFolderIdOrderByFolderNameAsc(Long parentFolderId);
}
