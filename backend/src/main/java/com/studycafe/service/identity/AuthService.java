package com.studycafe.service.identity;

import com.studycafe.config.JwtService;
import com.studycafe.domain.identity.User;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.identity.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/** Xác thực JWT — đăng nhập, refresh token. */
@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final UserAdminService admin;

    public AuthService(
            UserRepository users,
            PasswordEncoder encoder,
            JwtService jwt,
            UserAdminService admin
    ) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.admin = admin;
    }

    /** Đăng nhập email/password — từ chối nếu khóa hoặc sai mật khẩu. */
    public Tokens login(String email, String password) {
        User user = users.findByEmail(email)
                .orElseThrow(() -> new BusinessRuleViolationException("Invalid credentials"));
        user.ensureActive();
        if (!encoder.matches(password, user.getPasswordHash())) {
            throw new BusinessRuleViolationException("Invalid credentials");
        }
        return tokens(user);
    }

    /** Làm mới access token từ refresh token hợp lệ. */
    public Tokens refresh(String token) {
        String email = jwt.parse(token).getSubject();
        User user = users.findByEmail(email)
                .orElseThrow(() -> new BusinessRuleViolationException("User not found"));
        user.ensureActive();
        return tokens(user);
    }

    private Tokens tokens(User user) {
        List<String> roles = admin.roleCodes(user.getId());
        // Mặc định CUSTOMER nếu chưa gán role (phòng hờ)
        if (roles.isEmpty()) {
            roles = List.of("CUSTOMER");
        }
        return new Tokens(
                jwt.accessToken(user.getEmail(), user.getId(), roles),
                jwt.refreshToken(user.getEmail(), user.getId()),
                user.getId(),
                user.getEmail(),
                roles
        );
    }

    /** Kết quả đăng nhập/refresh — token + thông tin user để frontend dùng ngay. */
    public record Tokens(
            String accessToken,
            String refreshToken,
            Long userId,
            String email,
            List<String> roles
    ) {
    }
}
