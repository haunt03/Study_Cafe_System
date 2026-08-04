package com.studycafe.config;

import com.studycafe.service.identity.UserAdminService;
import com.studycafe.repository.identity.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@Profile("!test")
public class DataInitializer {
    @Bean
    ApplicationRunner seedAdmin(UserRepository users, UserAdminService admin, JdbcTemplate jdbc) {
        return args -> {
            if (!users.existsByEmail("admin@studycafe.local")) {
                var user = admin.register("admin@studycafe.local", "0000000000", "Admin@123");
                jdbc.update("INSERT INTO user_role(user_id,role_id) SELECT ?, id FROM role WHERE code='ADMIN'",
                        user.getId());
            }
        };
    }
}
