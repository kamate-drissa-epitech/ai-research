package com.research.ai_research.security;

import com.research.ai_research.common.ApiError;
import com.research.ai_research.common.ApiResponse;
import com.research.ai_research.common.ErrorCode;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import javax.swing.text.html.Option;
import java.io.IOException;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private static final String API_PREFIX = "/api/v1";
    private final ObjectMapper objectMapper;
    private final ConcurrentHashMap<String, Bucket> bucket = new ConcurrentHashMap<>();
    private final AntPathMatcher matcher = new AntPathMatcher();
    private final JwtService jwtService;


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Limit limit = resolveLimit(request);
        log.info("limit {}", limit);
        if (limit != null) {
            String key = limit.category() + ":" + resolveKey(request);

            Bucket bucket = this.bucket.computeIfAbsent(
                    key,
                    ignored -> newBucket(limit.capacity(),limit.duration())

            );

            if (!bucket.tryConsume(1)) {
                writeRateLimited(response);
                return;
            }
        }

        filterChain.doFilter(request, response);


    }

    private Bucket newBucket(int capacity, Duration period) {
        Bandwidth limit = Bandwidth.classic(
                capacity, Refill.intervally(capacity, period )
        );

        return Bucket.builder().addLimit(limit).build();
    }


    private void writeRateLimited(HttpServletResponse response) throws IOException {
        response.setStatus(ErrorCode.RATE_LIMIT_EXCEEDED.status().value());
        response.setContentType("application/json");

        ApiError apiError = ApiError.of(ErrorCode.RATE_LIMIT_EXCEEDED, "Too many requests");
        response.getWriter().write(objectMapper.writeValueAsString(
                ApiResponse.error(apiError, UUID.randomUUID().toString())
        ));

    }



    private record Limit(String category, int capacity, Duration duration) {

    }

    private Limit resolveLimit(HttpServletRequest request) {
        String path = request.getRequestURI();
        String method = request.getMethod();

        if (matches(method, path, HttpMethod.POST, API_PREFIX + "/auth/login")) {
            return new Limit("login",5, Duration.ofMinutes(1));
        }

        if (matches(method, path, HttpMethod.POST, API_PREFIX + "/auth/register")) {
            return new Limit("register",3, Duration.ofMinutes(1));
        }

        if (path.startsWith(API_PREFIX)) {
            return new Limit("general",120, Duration.ofMinutes(1));
        }

        return null;

    }

    private boolean matches(String method, String path, HttpMethod httpMethod, String pattern) {

        return method.equals(httpMethod.name())
                && matcher.match(pattern, path );
    }

    private String resolveKey(HttpServletRequest request) {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            Optional<AuthPrincipal> principal = jwtService.parse(header.substring(7));

            if (principal.isPresent()){
                return "user:" + principal.get().userId();
            }
        }

        return "ip:" + clientIp(request);

    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if ( forwardedFor != null && !forwardedFor.isEmpty() ) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }


}
