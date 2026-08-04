package com.studycafe.service.identity;

import com.studycafe.domain.identity.RoleCode;
import com.studycafe.domain.identity.User;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.identity.UserRepository;
import com.studycafe.service.audit.AuditService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/** Quản lý user — đăng ký, khóa/mở, gán role. */
@Service
@Transactional
public class UserAdminService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuditService audit;
    private final JdbcTemplate jdbc;

    public UserAdminService(
            UserRepository users,
            PasswordEncoder encoder,
            AuditService audit,
            JdbcTemplate jdbc
    ) {
        this.users = users;
        this.encoder = encoder;
        this.audit = audit;
        this.jdbc = jdbc;
    }

    /** Danh sách user (admin). */
    public List<User> findAll() {
        return users.findAll();
    }

    /**
     * Đăng ký tài khoản mới — tự gán role CUSTOMER sau khi lưu.
     * BR: email/phone không trùng.
     */
    public User register(String email, String phone, String password) {
        if (users.existsByEmail(email) || users.existsByPhone(phone)) {
            throw new BusinessRuleViolationException("Email or phone already exists");
        }
        User user = users.save(new User(email, phone, encoder.encode(password)));
        jdbc.update(
                "INSERT INTO user_role(user_id,role_id) SELECT ?, id FROM role WHERE code='CUSTOMER'",
                user.getId()
        );
        return user;
    }

    /** Khóa tài khoản. */
    public User lock(Long id) {
        User user = required(id);
        user.lock();
        audit.record(null, "LOCK", "USER", id, "Account locked");
        return user;
    }

    /** Mở khóa tài khoản. */
    public User unlock(Long id) {
        User user = required(id);
        user.unlock();
        audit.record(null, "UNLOCK", "USER", id, "Account unlocked");
        return user;
    }

    /** Gán lại toàn bộ role cho user. */
    public void assignRoles(Long id, Set<RoleCode> roles) {
        required(id);
        if (roles.isEmpty()) {
            throw new BusinessRuleViolationException("At least one role is required");
        }
        jdbc.update("DELETE FROM user_role WHERE user_id=?", id);
        for (RoleCode role : roles) {
            jdbc.update(
                    "INSERT INTO user_role(user_id,role_id) SELECT ?,id FROM role WHERE code=?",
                    id,
                    role.name()
            );
        }
        audit.record(null, "ASSIGN_ROLES", "USER", id, roles.toString());
    }

    /** Mã role của user. */
    public List<String> roleCodes(Long id) {
        return jdbc.queryForList(
                "SELECT r.code FROM role r JOIN user_role ur ON ur.role_id=r.id WHERE ur.user_id=?",
                String.class,
                id
        );
    }

    public User required(Long id) {
        return users.findById(id).orElseThrow(() -> new BusinessRuleViolationException("User not found"));
    }
}
