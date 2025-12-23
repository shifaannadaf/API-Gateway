package com.gateway;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.function.Supplier;

@Service
public class RoutingService {

    private final RestTemplate restTemplate;
    private final CircuitBreaker circuitBreaker;

    public RoutingService(CircuitBreakerRegistry circuitBreakerRegistry) {
        this.restTemplate = new RestTemplate();
        // Use circuit breaker defined in application.yml
        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker("backendService");
    }

    public ResponseEntity<String> forwardRequest(
            String backendUrl,
            String path,
            HttpMethod method,
            HttpEntity<?> entity) {

        String fullUrl = backendUrl + path;

        Supplier<ResponseEntity<String>> supplier =
                () -> restTemplate.exchange(fullUrl, method, entity, String.class);

        Supplier<ResponseEntity<String>> decoratedSupplier =
                CircuitBreaker.decorateSupplier(circuitBreaker, supplier);

        try {
            return decoratedSupplier.get();
        }
        catch (CallNotPermittedException ex) {
            // Circuit breaker is OPEN
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Service temporarily unavailable (circuit breaker open)");
        }
        catch (RestClientException ex) {
            // Backend is down / timeout / refused connection
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Backend service unavailable");
        }
    }
}
