package com.example.fuyuan.controller;

import com.example.fuyuan.common.Result;
import com.example.fuyuan.entity.AdminUser;
import com.example.fuyuan.service.AdminUserService;
import com.example.fuyuan.service.AuthTokenService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminUserService adminUserService;

    @Autowired
    private AuthTokenService authTokenService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) {
            return Result.fail("用户名或密码不能为空");
        }
        AdminUser user = adminUserService.findByUsername(username);
        if (user == null || !adminUserService.login(username, password)) {
            return Result.fail(401, "用户名或密码错误");
        }

        String role = user.getRole() == null || user.getRole().isBlank() ? "ADMIN" : user.getRole();
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        data.put("role", role);
        data.put("token", authTokenService.issue(user));
        return Result.ok(data);
    }

    @GetMapping("/me")
    public Result<Map<String, Object>> me(HttpServletRequest request) {
        AuthTokenService.AuthPrincipal principal = (AuthTokenService.AuthPrincipal) request.getAttribute(
                AuthTokenService.PRINCIPAL_ATTRIBUTE);
        Map<String, Object> data = new HashMap<>();
        data.put("username", principal.username());
        data.put("role", principal.role());
        data.put("expiresAt", principal.expiresAt());
        return Result.ok(data);
    }
}
