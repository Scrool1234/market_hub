package com.example.market_hub.user.controller;

import com.example.market_hub.user.dto.UpdateUserRequest;
import com.example.market_hub.user.dto.UserResponse;
import com.example.market_hub.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PatchMapping
    public ResponseEntity<UserResponse> update(@Valid @RequestBody UpdateUserRequest updateUserDTO) {
        return ResponseEntity.ok(userService.update(updateUserDTO));
    }

}
