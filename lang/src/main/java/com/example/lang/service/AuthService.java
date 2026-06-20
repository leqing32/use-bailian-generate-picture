package com.example.lang.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.lang.dto.ApiResponse;
import com.example.lang.dto.LoginRequest;
import com.example.lang.dto.RegisterRequest;
import com.example.lang.entity.User;
import com.example.lang.mapper.UserMapper;
import com.example.lang.security.JwtUtil;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * 认证服务。
 * <p>处理用户注册和登录，密码使用 SHA-256 哈希存储（简化方案，
 * 生产环境建议使用 BCrypt，此处为降低项目复杂度使用 SHA-256）。</p>
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public AuthService(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 用户注册。
     * @return ApiResponse 中包含 JWT token 和用户信息
     */
    public ApiResponse<?> register(RegisterRequest request) {
        // 检查用户名是否已存在
        User exist = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (exist != null) {
            return ApiResponse.fail("用户名已存在");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(hashPassword(request.getPassword()));
        user.setNickname(request.getUsername()); // 默认昵称等于用户名
        userMapper.insert(user);

        // 生成 token
        String token = jwtUtil.generateToken(user.getId());
        return ApiResponse.ok("注册成功", new AuthData(token, user.getId(), user.getUsername(), user.getNickname()));
    }

    /**
     * 用户登录。
     * @return ApiResponse 中包含 JWT token 和用户信息
     */
    public ApiResponse<?> login(LoginRequest request) {
        // 查找用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (user == null) {
            return ApiResponse.fail("用户名或密码错误");
        }

        // 验证密码
        if (!user.getPassword().equals(hashPassword(request.getPassword()))) {
            return ApiResponse.fail("用户名或密码错误");
        }

        // 生成 token
        String token = jwtUtil.generateToken(user.getId());
        return ApiResponse.ok("登录成功", new AuthData(token, user.getId(), user.getUsername(), user.getNickname()));
    }

    // ========== 密码哈希（SHA-256） ==========

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 算法不可用", e);
        }
    }

    // ========== 认证响应数据结构 ==========

    /** 登录/注册成功后的响应数据 */
    public static class AuthData {
        private String token;
        private Long userId;
        private String username;
        private String nickname;

        public AuthData(String token, Long userId, String username, String nickname) {
            this.token = token;
            this.userId = userId;
            this.username = username;
            this.nickname = nickname;
        }

        public String getToken() { return token; }
        public Long getUserId() { return userId; }
        public String getUsername() { return username; }
        public String getNickname() { return nickname; }
    }
}
