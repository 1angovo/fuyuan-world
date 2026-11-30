package com.example.fuyuan.config;

import com.example.fuyuan.common.Result;
import com.example.fuyuan.service.AuthTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final AuthTokenService tokenService;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(AuthTokenService tokenService, ObjectMapper objectMapper) {
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (isPublic(request, path)) {
            return true;
        }

        AuthTokenService.AuthPrincipal principal = tokenService.authenticate(request.getHeader("Authorization"));
        if (principal == null) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "登录已失效，请重新登录");
            return false;
        }
        if (path.startsWith("/api/comments") && !principal.isAdmin()) {
            writeError(response, HttpServletResponse.SC_FORBIDDEN, "业务操作员无留言审核权限");
            return false;
        }
        request.setAttribute(AuthTokenService.PRINCIPAL_ATTRIBUTE, principal);
        return true;
    }

    private boolean isPublic(HttpServletRequest request, String path) {
        String method = request.getMethod();
        if ("POST".equals(method) && "/api/admin/login".equals(path)) {
            return true;
        }
        if ("POST".equals(method) && "/api/comments".equals(path)) {
            return true;
        }
        if (!"GET".equals(method)) {
            return false;
        }
        if ("/api/comments".equals(path)) {
            return !"true".equalsIgnoreCase(request.getParameter("all"));
        }
        return isPublicReadPath(path, "/api/pets")
                || isPublicReadPath(path, "/api/diaries")
                || isPublicReadPath(path, "/api/photos")
                || isPublicReadPath(path, "/api/friends");
    }

    private boolean isPublicReadPath(String path, String basePath) {
        return path.equals(basePath) || path.startsWith(basePath + "/");
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), Result.fail(status, message));
    }
}
