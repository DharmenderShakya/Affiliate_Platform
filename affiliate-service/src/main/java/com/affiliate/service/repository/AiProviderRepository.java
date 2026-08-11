package com.affiliate.service.repository;

import com.affiliate.service.entity.AiProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AiProviderRepository extends JpaRepository<AiProvider, UUID> {

    Optional<AiProvider> findByName(String name);

    boolean existsByName(String name);

    Optional<AiProvider> findByDefaultProviderTrue();

    List<AiProvider> findByActiveTrue();
}
