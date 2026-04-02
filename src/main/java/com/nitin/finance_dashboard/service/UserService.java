package com.nitin.finance_dashboard.service;

import com.nitin.finance_dashboard.model.UserStatus;
import com.nitin.finance_dashboard.model.User;
import com.nitin.finance_dashboard.exception.ResourceNotFoundException;
import com.nitin.finance_dashboard.dto.request.*;
import com.nitin.finance_dashboard.dto.response.*;
import com.nitin.finance_dashboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("A user with email '" + request.email() + "' already exists");
        }
        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .role(request.role())
                .status(UserStatus.ACTIVE)
                .build();
        User saved = userRepository.save(user);
        log.info("Created user: {} [{}] ({})", saved.getName(), saved.getRole(), saved.getId());
        return UserResponse.from(saved);
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(UUID id) {
        return userRepository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    @Transactional
    public UserResponse updateRole(UUID id, UpdateRoleRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setRole(request.role());
        log.info("Role updated for user {} → {}", id, request.role());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateStatus(UUID id, UpdateStatusRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setStatus(request.status());
        log.info("Status updated for user {} → {}", id, request.status());
        return UserResponse.from(userRepository.save(user));
    }
}



