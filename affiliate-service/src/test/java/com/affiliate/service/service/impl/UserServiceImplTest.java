package com.affiliate.service.service.impl;

import com.affiliate.service.dto.response.UserSummaryResponse;
import com.affiliate.service.entity.Role;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.UserNotFoundException;
import com.affiliate.service.mapper.UserMapper;
import com.affiliate.service.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Spy
    private UserMapper userMapper = new UserMapper();

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void getById_returnsSummary_whenUserExists() {
        UUID userId = UUID.randomUUID();
        Role adminRole = Role.builder().name("ADMIN").build();
        User user = User.builder()
                .email("jane.doe@example.com")
                .firstName("Jane")
                .lastName("Doe")
                .roles(Set.of(adminRole))
                .build();
        user.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        UserSummaryResponse result = userService.getById(userId);

        assertThat(result.id()).isEqualTo(userId);
        assertThat(result.email()).isEqualTo("jane.doe@example.com");
        assertThat(result.firstName()).isEqualTo("Jane");
        assertThat(result.lastName()).isEqualTo("Doe");
        assertThat(result.roles()).containsExactly("ADMIN");
    }

    @Test
    void getById_throws_whenUserNotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(userId))
                .isInstanceOf(UserNotFoundException.class);
    }
}
