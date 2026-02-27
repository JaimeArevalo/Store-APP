package com.store.products.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final int maxRequestsPerMinute;
    private final Map<String, RateLimitEntry> requestCounts = new ConcurrentHashMap<>();

    public RateLimitInterceptor(@Value("${app.rate-limit.max-requests-per-minute:100}") int maxRequestsPerMinute) {
        this.maxRequestsPerMinute = maxRequestsPerMinute;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String clientId = getClientIdentifier(request);
        long currentMinute = System.currentTimeMillis() / 60000;

        RateLimitEntry entry = requestCounts.compute(clientId, (k, v) -> {
            if (v == null || v.minute != currentMinute) {
                return new RateLimitEntry(currentMinute, new AtomicInteger(1));
            }
            v.count.incrementAndGet();
            return v;
        });

        if (entry.count.get() > maxRequestsPerMinute) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write("{\"errors\":[{\"status\":\"429\",\"code\":\"RATE_LIMIT_EXCEEDED\",\"title\":\"Too Many Requests\",\"detail\":\"Maximum requests per minute exceeded\"}]}");
            return false;
        }
        return true;
    }

    private String getClientIdentifier(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private record RateLimitEntry(long minute, AtomicInteger count) {}
}
