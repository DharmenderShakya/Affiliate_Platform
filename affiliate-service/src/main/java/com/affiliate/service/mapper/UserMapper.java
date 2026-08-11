package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.UserSummaryResponse;
import com.affiliate.service.entity.Role;
import com.affiliate.service.entity.User;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserMapper {

    public UserSummaryResponse toSummary(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRoles().stream().map(Role::getName).collect(Collectors.toSet())
        );
    }
}
