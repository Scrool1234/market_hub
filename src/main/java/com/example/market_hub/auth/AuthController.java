package com.example.market_hub.auth;

import com.example.market_hub.auth.dto.CredentialsDTO;
import com.example.market_hub.auth.dto.RefreshTokenDTO;
import com.example.market_hub.auth.dto.AuthDTO;
import com.example.market_hub.user.dto.CreateUserRequest;
import com.example.market_hub.user.dto.UserResponse;
import com.example.market_hub.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody @Valid CreateUserRequest createUserRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(createUserRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthDTO> login(@RequestBody @Valid CredentialsDTO credentialsDTO) {
        return ResponseEntity.ok(authService.login(credentialsDTO));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthDTO> refreshToken(@RequestBody RefreshTokenDTO refreshTokenDTO) {
        return ResponseEntity.ok(authService.refreshToken(refreshTokenDTO));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> profile(@AuthenticationPrincipal UserDetails authentication) {
        return ResponseEntity.ok(userService.getCurrentUser(authentication.getUsername()));
    }

}
