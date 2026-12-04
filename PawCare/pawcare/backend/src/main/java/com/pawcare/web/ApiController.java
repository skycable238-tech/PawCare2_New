package com.pawcare.web;

import com.pawcare.core.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

@RestController
public class ApiController {
    private final Router router;

    public ApiController(Router router) { this.router = router; }

    @RequestMapping("/api/**")
    public Object handle(HttpServletRequest request,
                         @RequestParam Map<String, String> query,
                         @RequestBody(required = false) Map<String, Object> body) {
        String path = request.getRequestURI().substring(request.getContextPath().length() + "/api/".length());
        String auth = request.getHeader("Authorization");
        String token = auth != null && auth.startsWith("Bearer ") ? auth.substring(7) : null;
        return router.handle(request.getMethod(), path, query, body == null ? Map.of() : body, token);
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, Object>> rejected(ApiException e) {
        return ResponseEntity.status(e.status).body(Map.of("message", e.getMessage(), "fields", e.fields));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> unreadable() {
        return ResponseEntity.badRequest().body(Map.of("message", "The request could not be read."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> failed(Exception e) {
        LoggerFactory.getLogger(ApiController.class).error("Request failed", e);
        return ResponseEntity.status(500).body(Map.of("message", "Something went wrong. Please try again."));
    }
}
