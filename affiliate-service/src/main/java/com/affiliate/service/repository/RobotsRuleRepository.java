package com.affiliate.service.repository;

import com.affiliate.service.entity.RobotsRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RobotsRuleRepository extends JpaRepository<RobotsRule, UUID> {

    List<RobotsRule> findAllByOrderByDisplayOrderAsc();
}
