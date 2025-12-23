package com.gateway;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

@RestController
public class GatewayController {

    @Autowired
    private RoutingService routingService;

    @Autowired
    private RateLimiter rateLimiter;

    @Value("${BACKEND_URL:http://backend:8081}")
    private String backendUrl;

    // Public /hello endpoint
    @GetMapping("/hello")
    public ResponseEntity<String> hello() {
        return routingService.forwardRequest(backendUrl, "/hello", HttpMethod.GET, null);
    }

    // Dynamic API routing for /api/**
    @RequestMapping("/api/**")
    public ResponseEntity<String> handleRequest(HttpServletRequest request,
                                                @RequestBody(required = false) String body) {

        // Determine client identifier for rate limiting
        String authHeader = request.getHeader("Authorization");
        String clientId;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            clientId = JWTUtil.getUsername(token);
        } else {
            // Use client IP if no JWT
            clientId = request.getRemoteAddr();
        }

        // Check rate limit
        if (!rateLimiter.isAllowed(clientId)) {
            return ResponseEntity.status(429).body("Rate limit exceeded");
        }

        // Copy headers
        HttpHeaders headers = new HttpHeaders();
        Collections.list(request.getHeaderNames())
                .forEach(name -> headers.add(name, request.getHeader(name)));

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        String path = request.getRequestURI().substring("/api".length());
        HttpMethod method = HttpMethod.valueOf(request.getMethod());

        return routingService.forwardRequest(backendUrl, path, method, entity);
    }
}
