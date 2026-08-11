package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.RecentUserResponse;
import com.affiliate.service.entity.Role;
import com.affiliate.service.entity.User;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RecentUserMapper {

    public RecentUserResponse toRecentUser(User user) {
        Set<String> roles = user.getRoles().stream().map(Role::getName).collect(Collectors.toSet());
        return new RecentUserResponse(
                user.getId(),
                user.getFirstName() + " " + user.getLastName(),
                user.getEmail(),
                roles,
                user.getCreatedAt()
        );
    }
}
