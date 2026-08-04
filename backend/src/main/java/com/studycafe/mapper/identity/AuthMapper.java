package com.studycafe.mapper.identity;

import com.studycafe.dto.identity.response.TokenResponse;
import com.studycafe.service.identity.AuthService;
import org.springframework.stereotype.Component;

/** Map kết quả AuthService sang TokenResponse. */
@Component
public class AuthMapper {

    /** Chuyển Tokens nội bộ → DTO trả về client. */
    public TokenResponse toResponse(AuthService.Tokens tokens) {
        return new TokenResponse(
                tokens.accessToken(),
                tokens.refreshToken(),
                tokens.userId(),
                tokens.email(),
                tokens.roles()
        );
    }
}
