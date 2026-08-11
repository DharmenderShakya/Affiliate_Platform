package com.affiliate.service.repository;

import com.affiliate.service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByActiveTrue();

    long countByEmailVerifiedTrue();

    List<User> findTop5ByOrderByCreatedAtDesc();

    @Query("select r.name as roleName, count(u) as userCount from User u join u.roles r group by r.name")
    List<RoleUserCount> countUsersByRole();

    interface RoleUserCount {
        String getRoleName();
        long getUserCount();
    }
}
