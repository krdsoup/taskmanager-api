package com.taskmanager.api.user;

import com.taskmanager.api.common.BaseService;
import com.taskmanager.api.common.TaskManagerException;
import com.taskmanager.api.security.JwtProperties;
import com.taskmanager.api.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService extends BaseService {

    private final UserMapper userMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final PasswordEncoder passwordEncoder;

    private static final String REDIS_ACCESS_PREFIX = "auth:access:";
    private static final String REDIS_REFRESH_PREFIX = "auth:refresh:";

    public Map<String, Object> login(String loginId, String password) {
        if (loginId == null || loginId.trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Login ID is required.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Password is required.");
        }

        UserDTO user = userMapper.findByLoginId(loginId.trim());
        if (user == null) {
            throw new TaskManagerException(HttpStatus.UNAUTHORIZED, "Invalid login ID or password.");
        }

        if (!"Y".equals(user.getUseYn())) {
            throw new TaskManagerException(HttpStatus.FORBIDDEN, "Account is disabled.");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new TaskManagerException(HttpStatus.UNAUTHORIZED, "Invalid login ID or password.");
        }

        log.info("User logged in: {}", user.getLoginId());
        return issueTokens(String.valueOf(user.getUserId()), user.getRole(), user);
    }

    public void register(String loginId, String password, String userName, String email) {
        if (loginId == null || loginId.trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Login ID is required.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Password is required.");
        }
        if (userName == null || userName.trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "User name is required.");
        }

        UserDTO existing = userMapper.findByLoginId(loginId.trim());
        if (existing != null) {
            throw new TaskManagerException(HttpStatus.CONFLICT, "Login ID already exists.");
        }

        UserDTO user = UserDTO.builder()
                .loginId(loginId.trim())
                .password(passwordEncoder.encode(password))
                .userName(userName.trim())
                .email(email != null ? email.trim() : null)
                .role("USER")
                .useYn("Y")
                .build();

        userMapper.insertUser(user);
        log.info("User registered: {}", user.getLoginId());
    }

    public List<UserDTO> getAllUsers() {
        List<UserDTO> users = userMapper.findAll();
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    public List<UserDTO> searchUsers(String keyword, Long excludeProjectId) {
        if (keyword == null || keyword.trim().length() < 2) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Search keyword must be at least 2 characters.");
        }
        String trimmed = keyword.trim();
        List<UserDTO> users;
        if (excludeProjectId != null) {
            users = userMapper.searchUsersExcludingProject(trimmed, excludeProjectId);
        } else {
            users = userMapper.searchUsers(trimmed);
        }
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    public UserDTO getUserById(Long userId) {
        UserDTO user = userMapper.findById(userId);
        if (user == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "User not found.");
        }
        user.setPassword(null);
        return user;
    }

    public void logout(String userId) {
        redisTemplate.delete(REDIS_ACCESS_PREFIX + userId);
        redisTemplate.delete(REDIS_REFRESH_PREFIX + userId);
        log.info("User logged out: {}", userId);
    }

    private Map<String, Object> issueTokens(String userId, String role, UserDTO user) {
        String accessToken = jwtTokenProvider.generateAccessToken(userId, role);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userId, role);

        redisTemplate.opsForValue().set(
                REDIS_ACCESS_PREFIX + userId,
                accessToken,
                jwtProperties.getAccessTokenExpiration(), TimeUnit.MILLISECONDS
        );

        redisTemplate.opsForValue().set(
                REDIS_REFRESH_PREFIX + userId,
                refreshToken,
                jwtProperties.getRefreshTokenExpiration(), TimeUnit.MILLISECONDS
        );

        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("userId", user.getUserId());
        result.put("loginId", user.getLoginId());
        result.put("userName", user.getUserName());
        result.put("role", user.getRole());
        return result;
    }
}
