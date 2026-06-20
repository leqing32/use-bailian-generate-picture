package com.example.lang.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器。
 * <p>拦截所有请求，验证 Authorization header 中的 JWT token。
 * 登录、注册、模型列表等接口放行（无需认证）。</p>
 *
 * <p>认证后的用户 ID 存储在 request attribute "userId" 中，
 * Controller 通过 {@link JwtUtil#getUserIdFromToken(String)} 获取。</p>
 */
@Component
@Order(1)
public class JwtAuthFilter extends OncePerRequestFilter {

    /** 无需认证的路径前缀 */
    private static final String[] PUBLIC_PATHS = {
            "/api/auth/",       // 登录、注册
            "/api/models",       // 模型列表
            "/api/chat",         // 旧版聊天（兼容）
            "/api/chat2",        // 旧版智能聊天（兼容）
            "/qwen/",            // 旧版 Qwen 接口
            "/swagger",          // Knife4j 接口文档
            "/v3/api-docs",      // OpenAPI 文档
            "/webjars/"          // Swagger 静态资源
    };

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        for (String publicPath : PUBLIC_PATHS) {
            if (path.startsWith(publicPath)) {
                return true; // 放行，不执行此过滤器
            }
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        // 从 header 中获取 token
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":false,\"message\":\"未登录，请先登录\"}");
            return;
        }

        String token = authHeader.substring(7);

        if (!jwtUtil.validateToken(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":false,\"message\":\"token 已失效，请重新登录\"}");
            return;
        }

        // 将用户 ID 存入请求属性，供 Controller 使用
        Long userId = jwtUtil.getUserIdFromToken(token);
        request.setAttribute("userId", userId);
        chain.doFilter(request, response);
    }
}
