package com.studycafe.controller.identity;

import com.studycafe.dto.identity.request.LoginRequest;
import com.studycafe.dto.identity.request.RefreshRequest;
import com.studycafe.dto.identity.request.RegisterRequest;
import com.studycafe.dto.identity.response.TokenResponse;
import com.studycafe.dto.identity.response.UserResponse;
import com.studycafe.mapper.identity.AuthMapper;
import com.studycafe.mapper.identity.UserMapper;
import com.studycafe.service.identity.AuthService;
import com.studycafe.service.identity.UserAdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserAdminService users;
    private final AuthService auth;
    private final UserMapper userMapper;
    private final AuthMapper authMapper;

    public AuthController(
            UserAdminService users,
            AuthService auth,
            UserMapper userMapper,
            AuthMapper authMapper
    ) {
        this.users = users;
        this.auth = auth;
        this.userMapper = userMapper;
        this.authMapper = authMapper;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        var user = users.register(request.email(), request.phone(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toResponse(user));
    }

    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest request) {
        return authMapper.toResponse(auth.login(request.email(), request.password()));
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@RequestBody RefreshRequest request) {
        return authMapper.toResponse(auth.refresh(request.refreshToken()));
    }
}
