package com.research.ai_research.user;

import com.research.ai_research.security.JwtService;
import com.research.ai_research.user.dto.AuthResponse;
import com.research.ai_research.user.dto.LoginRequest;
import com.research.ai_research.user.dto.RegisterRequest;
import com.research.ai_research.user.dto.UserResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) throws Exception {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new Exception("Email already in use");
        }

        if (CommonPasswords.COMMON_PASSWORDS.contains(request.password().toLowerCase())) {
            throw new Exception("That password are too common - Please choose another one");
        }

        User user = User.register(email,
                passwordEncoder.encode(request.password()),
                request.fullName());
        User savedUser = userRepository.save(user);

        return  toAuthResponse(savedUser);
    }

    public AuthResponse login(LoginRequest request) throws Exception {
        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email).orElseThrow(() -> new  BadCredentialsException("Invalid email exception"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalide email exception");

        }

        if (user.getStatus() == UserStatus.SUSPEND) {
            throw new Exception("This Account has been suspended");
        }

        return  toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user) {
        String jwtToken = jwtService.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name()
        );

        return new AuthResponse(
                jwtToken,
                UserResponse.from(user)
        );
    }


}
