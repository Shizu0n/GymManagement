package com.example.demo.config;

import java.io.IOException;
import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Rate limit por IP em janela fixa de 1 minuto, em memória (uma instância da API).
 *
 * Padrão: 100 requisições por minuto por IP (app.rate-limit.requests-per-minute /
 * env RATE_LIMIT_PER_MINUTE). Acima disso responde 429 com Retry-After.
 * Atrás de proxy reverso, configure server.forward-headers-strategy=native para
 * getRemoteAddr() refletir o IP real; X-Forwarded-For não é lido diretamente
 * para não permitir que o cliente escolha o próprio IP.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MILLIS = 60_000L;
    private static final int CLEANUP_THRESHOLD = 10_000;

    private final int limit;
    private final boolean enabled;
    private final Clock clock;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Autowired
    public RateLimitFilter(
            @Value("${app.rate-limit.requests-per-minute:100}") int limit,
            @Value("${app.rate-limit.enabled:true}") boolean enabled) {
        this(limit, enabled, Clock.systemUTC());
    }

    RateLimitFilter(int limit, boolean enabled, Clock clock) {
        if (limit < 1) {
            throw new IllegalArgumentException("app.rate-limit.requests-per-minute deve ser >= 1");
        }
        this.limit = limit;
        this.enabled = enabled;
        this.clock = clock;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !enabled || "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long now = clock.millis();
        long windowStart = now - (now % WINDOW_MILLIS);
        if (windows.size() > CLEANUP_THRESHOLD) {
            windows.values().removeIf(w -> w.start < windowStart);
        }

        Window window = windows.compute(request.getRemoteAddr(),
                (ip, current) -> current == null || current.start != windowStart ? new Window(windowStart) : current);
        int used = window.count.incrementAndGet();
        long resetSeconds = Math.max(1, (windowStart + WINDOW_MILLIS - now + 999) / 1000);

        response.setHeader("RateLimit-Limit", String.valueOf(limit));
        response.setHeader("RateLimit-Remaining", String.valueOf(Math.max(0, limit - used)));
        response.setHeader("RateLimit-Reset", String.valueOf(resetSeconds));

        if (used > limit) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(resetSeconds));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(
                    "{\"status\":429,\"error\":\"Too Many Requests\","
                    + "\"message\":\"Muitas requisições. Tente novamente em alguns instantes.\"}");
            return;
        }
        chain.doFilter(request, response);
    }

    private static final class Window {
        private final long start;
        private final AtomicInteger count = new AtomicInteger();

        private Window(long start) {
            this.start = start;
        }
    }
}
