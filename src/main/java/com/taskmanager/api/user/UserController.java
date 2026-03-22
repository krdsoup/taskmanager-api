package com.taskmanager.api.user;

import com.taskmanager.api.common.ApiResponse;
import com.taskmanager.api.common.BaseController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController extends BaseController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDTO>>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return success(users);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<UserDTO>>> searchUsers(
            @RequestParam("keyword") String keyword,
            @RequestParam(value = "excludeProjectId", required = false) Long excludeProjectId) {
        List<UserDTO> users = userService.searchUsers(keyword, excludeProjectId);
        return success(users);
    }
}
