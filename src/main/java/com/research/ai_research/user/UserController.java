package com.research.ai_research.user;

import com.research.ai_research.common.ApiResponse;
import com.research.ai_research.security.CurrentUser;
import com.research.ai_research.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> me(
            @CurrentUser UUID userId) throws Exception {
        User user = userService.getUserById(userId);
        UserResponse userResponse = UserResponse.from(user);

        return ResponseEntity.ok(ApiResponse.ok(
                userResponse
        ));

    }
}
