package com.affiliate.service.repository;

import com.affiliate.service.entity.Redirect;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RedirectRepository extends JpaRepository<Redirect, UUID> {

    Optional<Redirect> findBySourcePath(String sourcePath);

    boolean existsBySourcePath(String sourcePath);

    List<Redirect> findByTargetPath(String targetPath);
}
