package com.kvickly.config.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final StringRedisTemplate redis;

    private static final double ANON_CAPACITY = 60.0;
    private static final double ANON_REFILL_RATE = 1.0;

    private static final double AUTH_CAPACITY = 120.0;
    private static final double AUTH_REFILL_RATE = 2.0;

    private static final String LUA_SCRIPT =
            "local tokens_key = KEYS[1]\n" +
            "local timestamp_key = KEYS[2]\n" +
            "local capacity = tonumber(ARGV[1])\n" +
            "local refill_rate = tonumber(ARGV[2])\n" +
            "local now = tonumber(ARGV[3])\n" +
            "local requested = tonumber(ARGV[4])\n" +
            "\n" +
            "local last_tokens = tonumber(redis.call('get', tokens_key))\n" +
            "if last_tokens == nil then\n" +
            "    last_tokens = capacity\n" +
            "end\n" +
            "\n" +
            "local last_updated = tonumber(redis.call('get', timestamp_key))\n" +
            "if last_updated == nil then\n" +
            "    last_updated = now\n" +
            "end\n" +
            "\n" +
            "local delta = math.max(0, now - last_updated)\n" +
            "local tokens = math.min(capacity, last_tokens + delta * refill_rate)\n" +
            "\n" +
            "if tokens < requested then\n" +
            "    return {0, tokens}\n" +
            "else\n" +
            "    tokens = tokens - requested\n" +
            "    redis.call('set', tokens_key, tokens)\n" +
            "    redis.call('set', timestamp_key, now)\n" +
            "    redis.call('expire', tokens_key, 120)\n" +
            "    redis.call('expire', timestamp_key, 120)\n" +
            "    return {1, tokens}\n" +
            "end";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String identifier = resolveIdentifier(request);
        String tokensKey = "ratelimit:tokens:" + identifier;
        String timestampKey = "ratelimit:ts:" + identifier;

        double capacity = isAnonymous() ? ANON_CAPACITY : AUTH_CAPACITY;
        double refillRate = isAnonymous() ? ANON_REFILL_RATE : AUTH_REFILL_RATE;
        long now = Instant.now().getEpochSecond();

        try {
            org.springframework.data.redis.core.script.RedisScript<List> script =
                    org.springframework.data.redis.core.script.RedisScript.of(LUA_SCRIPT, List.class);

            List<Long> result = redis.execute(
                    script,
                    List.of(tokensKey, timestampKey),
                    String.valueOf(capacity),
                    String.valueOf(refillRate),
                    String.valueOf(now),
                    "1"
            );

            if (result != null && !result.isEmpty() && result.get(0) == 0L) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setHeader("Retry-After", "60");
                response.setContentType("application/json");
                response.getWriter().write("{\"status\":429,\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded\"}");
                return;
            }
        } catch (Exception e) {
        }

        filterChain.doFilter(request, response);
    }

    private String resolveIdentifier(HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof Jwt jwt) {
            return "user:" + jwt.getSubject();
        }
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        } else {
            ip = ip.split(",")[0].trim();
        }
        return "ip:" + ip;
    }

    private boolean isAnonymous() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser");
    }
}
