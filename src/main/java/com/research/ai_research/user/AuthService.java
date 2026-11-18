package com.research.ai_research.user;

import com.research.ai_research.user.dto.AuthResponse;
import com.research.ai_research.user.dto.RegisterRequest;
import com.research.ai_research.user.dto.UserResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    @Transactional
    public AuthResponse register(RegisterRequest request) throws Exception {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new Exception("Email already in use");
        }

        if (CommonPasswords.COMMON_PASSWORDS.contains(request.password().toLowerCase())) {
            throw new Exception("That password are too common - Please choose another one");
        }

        User user = User.register(email, request.password(), request.fullName());
        User savedUser = userRepository.save(user);

        return  toAuthResponse(savedUser);
    }

    private AuthResponse toAuthResponse(User user) {
        return new AuthResponse(
                "access token",
                UserResponse.from(user)
        );
    }


}
