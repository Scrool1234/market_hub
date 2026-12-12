package com.example.market_hub.user.service;

import com.example.market_hub.auth.AuthService;
import com.example.market_hub.user.mapper.UserMapper;
import com.example.market_hub.user.dto.UpdateUserRequest;
import com.example.market_hub.user.dto.UserResponse;
import com.example.market_hub.user.entity.User;
import com.example.market_hub.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final AuthService authenticationService;

    public UserResponse update(UpdateUserRequest updateUserRequest) {

        User user = authenticationService.getCurrentUser().getCart().getUser();

        if(updateUserRequest.firstName() != null) {
            user.setFirstName(updateUserRequest.firstName());
        }

        if(updateUserRequest.lastName() != null) {
            user.setLastName(updateUserRequest.lastName());
        }

        User savedUser = userRepository.save(user);
        log.info("User with id {} updated successfully", savedUser.getId());
        return userMapper.toUserResponse(savedUser);
    }

    public void delete(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        userRepository.delete(user);
        log.info("User account with id {} deleted successfully", userId);
    }

    public List<UserResponse> getAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toUserResponse)
                .collect(Collectors.toList());
    }

    public UserResponse getById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return userMapper.toUserResponse(user);
    }

    public UserResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return userMapper.toUserResponse(user);
    }

}
