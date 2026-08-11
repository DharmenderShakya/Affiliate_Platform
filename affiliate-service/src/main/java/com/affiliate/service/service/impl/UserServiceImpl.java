package com.affiliate.service.service.impl;

import com.affiliate.service.dto.response.UserSummaryResponse;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.UserNotFoundException;
import com.affiliate.service.mapper.UserMapper;
import com.affiliate.service.repository.UserRepository;
import com.affiliate.service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserSummaryResponse getById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        return userMapper.toSummary(user);
    }
}
