package com.taskmanager.api.user;

import com.taskmanager.api.common.ApiResponse;
import com.taskmanager.api.common.BaseController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController extends BaseController {

    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@RequestBody Map<String, String> request) {
        String loginId = request.get("loginId");
        String password = request.get("password");
        Map<String, Object> response = userService.login(loginId, password);
        return success(response);
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@RequestBody Map<String, String> request) {
        String loginId = request.get("loginId");
        String password = request.get("password");
        String userName = request.get("userName");
        String email = request.get("email");
        userService.register(loginId, password, userName, email);
        return success("Registration completed.", null);
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO>> me(Authentication authentication) {
        if (authentication == null) {
            throw new com.taskmanager.api.common.TaskManagerException(
                    org.springframework.http.HttpStatus.UNAUTHORIZED, "Not authenticated.");
        }
        Long userId = Long.parseLong(authentication.getName());
        UserDTO user = userService.getUserById(userId);
        return success(user);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(Authentication authentication) {
        if (authentication != null) {
            userService.logout(authentication.getName());
        }
        return success("Logged out successfully.", null);
    }
}
