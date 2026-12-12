package com.example.market_hub.auth;

import com.example.market_hub.auth.dto.CredentialsDTO;
import com.example.market_hub.auth.dto.RefreshTokenDTO;
import com.example.market_hub.core.exception.ResourceNotFoundException;
import com.example.market_hub.user.dto.CreateUserRequest;
import com.example.market_hub.user.dto.UserResponse;
import com.example.market_hub.user.entity.Role;
import com.example.market_hub.user.entity.RoleName;
import com.example.market_hub.user.entity.User;
import com.example.market_hub.core.exception.DuplicateResourceException;
import com.example.market_hub.user.mapper.UserMapper;
import com.example.market_hub.user.repository.RoleRepository;
import com.example.market_hub.user.repository.UserRepository;
import com.example.market_hub.auth.dto.AuthDTO;
import com.example.market_hub.auth.security.JwtService;
import com.example.market_hub.auth.security.SecurityUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse register(CreateUserRequest createUserRequest) {

        if(userRepository.existsByEmail(createUserRequest.email())) {
            throw new DuplicateResourceException("User with this email already exists");
        }

        Role role = roleRepository.findByName(RoleName.USER.name())
                .orElseThrow(() -> new ResourceNotFoundException("Role USER not found"));

        User user = User.builder()
                .firstName(createUserRequest.firstName())
                .lastName(createUserRequest.lastName())
                .email(createUserRequest.email())
                .password(passwordEncoder.encode(createUserRequest.password()))
                .phone(createUserRequest.phone())
                .role(role)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User with id {} saved successfully", savedUser.getId());
        return userMapper.toUserResponse(savedUser);
    }

    public AuthDTO login(CredentialsDTO credentialsDTO) {
        User user = userRepository.findByEmail(credentialsDTO.email())
                .orElseThrow(() ->  new BadCredentialsException("Invalid username or password"));

        if(passwordEncoder.matches(credentialsDTO.password(), user.getPassword())) {
            return jwtService.generateAuthDTO(user.getEmail());
        }
        throw new BadCredentialsException("Invalid username or password");
    }

    public AuthDTO refreshToken(RefreshTokenDTO refreshTokenDTO) {
        return jwtService.refreshToken(refreshTokenDTO.refreshToken());
    }

    public User getCurrentUser() {
        return getCurrentUserDetails().user();
    }

    private SecurityUserDetails getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("User is not authenticated");
        }
        return (SecurityUserDetails) authentication.getPrincipal();
    }

}
