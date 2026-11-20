package com.research.ai_research.security;

import java.util.UUID;

public record AuthPrincipal(
        UUID userId,
        String email,
        String role
) {
}
