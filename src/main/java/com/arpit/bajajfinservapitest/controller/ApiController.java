package com.arpit.bajajfinservapitest.controller;

import com.arpit.bajajfinservapitest.service.LogicService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/")
public class ApiController {

    @Value("${bfhl.official.email}")
    private String officialEmail;

    private final LogicService logicService;

    public ApiController(LogicService logicService) {
        this.logicService = logicService;
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "is_success", true,
                "official_email", officialEmail));
    }

    @PostMapping("/bfhl")
    public ResponseEntity<?> bfhl(@RequestBody Map<String, Object> body) {

        if (body == null || body.size() != 1) {
            return badRequest("Request must contain exactly one key");
        }

        String key = body.keySet().iterator().next();
        Object value = body.get(key);

        try {
            Object result = logicService.process(key, value);

            return ResponseEntity.ok(Map.of(
                    "is_success", true,
                    "official_email", officialEmail,
                    "data", result));

        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        } catch (Exception e) {
            // Log the actual error for debugging
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "is_success", false,
                    "error", "Internal Server Error: " + e.getMessage()));
        }
    }

    private ResponseEntity<?> badRequest(String msg) {
        return ResponseEntity.badRequest().body(Map.of(
                "is_success", false,
                "error", msg));
    }
}
