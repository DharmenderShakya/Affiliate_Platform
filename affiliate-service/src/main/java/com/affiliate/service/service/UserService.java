package com.affiliate.service.service;

import com.affiliate.service.dto.response.UserSummaryResponse;

import java.util.UUID;

public interface UserService {

    UserSummaryResponse getById(UUID userId);
}
