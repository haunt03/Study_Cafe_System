package com.studycafe.controller.identity;

import com.studycafe.domain.identity.RoleCode;
import com.studycafe.dto.identity.response.UserResponse;
import com.studycafe.mapper.identity.UserMapper;
import com.studycafe.service.identity.UserAdminService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserAdminService admin;
    private final UserMapper userMapper;

    public UserController(UserAdminService admin, UserMapper userMapper) {
        this.admin = admin;
        this.userMapper = userMapper;
    }

    @GetMapping
    public List<UserResponse> list() {
        return userMapper.toResponseList(admin.findAll());
    }

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return userMapper.toResponse(admin.required(id));
    }

    @GetMapping("/{id}/roles")
    public List<String> getRoles(@PathVariable Long id) {
        return admin.roleCodes(id);
    }

    @PostMapping("/{id}/lock")
    public UserResponse lock(@PathVariable Long id) {
        return userMapper.toResponse(admin.lock(id));
    }

    @PostMapping("/{id}/unlock")
    public UserResponse unlock(@PathVariable Long id) {
        return userMapper.toResponse(admin.unlock(id));
    }

    @PutMapping("/{id}/roles")
    public List<String> setRoles(@PathVariable Long id, @RequestBody Set<RoleCode> roles) {
        admin.assignRoles(id, roles);
        return admin.roleCodes(id);
    }
}
