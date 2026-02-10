package com.arpit.bajajfinservapitest.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LogicService {

    @Autowired
    private RestTemplate restTemplate;

    public Object process(String key, Object value) {

        return switch (key) {
            case "fibonacci" -> fibonacci((Integer) value);
            case "prime" -> primes((List<Integer>) value);
            case "lcm" -> lcm((List<Integer>) value);
            case "hcf" -> hcf((List<Integer>) value);
            case "AI" -> {
                if (!(value instanceof String) || ((String) value).isBlank()) {
                    throw new IllegalArgumentException("AI question must be a non-empty string");
                }
                yield aiResponse((String) value);
            }
            default -> throw new IllegalArgumentException("Invalid key");
        };
    }

    private List<Integer> fibonacci(int n) {
        if (n <= 0) return List.of();

        List<Integer> list = new ArrayList<>();
        int a = 0, b = 1;

        for (int i = 0; i < n; i++) {
            list.add(a);
            int c = a + b;
            a = b;
            b = c;
        }
        return list;
    }

    private List<Integer> primes(List<Integer> nums) {
        return nums.stream()
                .filter(this::isPrime)
                .toList();
    }

    private boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; i * i <= n; i++)
            if (n % i == 0) return false;
        return true;
    }

    private int hcf(List<Integer> nums) {
        return nums.stream().reduce(this::gcd).orElseThrow();
    }

    private int lcm(List<Integer> nums) {
        return nums.stream().reduce(this::lcmTwo).orElseThrow();
    }

    private int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    private int lcmTwo(int a, int b) {
        return a * (b / gcd(a, b));
    }

    private String aiResponse(String question) {

        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("AI API key not configured");
        }

        String url =
            "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent?key="
            + apiKey;

        Map<String, Object> body = Map.of(
            "contents", List.of(
                Map.of(
                    "parts", List.of(
                        Map.of("text", "Answer with ONLY ONE WORD and nothing else.\nQuestion: " + question)
                    )
                )
            )
        );

        Map<?, ?> response = restTemplate.postForObject(url, body, Map.class);

        return extractSingleWord(response);
    }

    private String extractSingleWord(Map<?, ?> response) {

        try {
            List<?> candidates = (List<?>) response.get("candidates");
            Map<?, ?> content = (Map<?, ?>) candidates.get(0);
            Map<?, ?> contentData = (Map<?, ?>) content.get("content");
            List<?> parts = (List<?>) contentData.get("parts");
            Map<?, ?> textPart = (Map<?, ?>) parts.get(0);

            String text = textPart.get("text").toString();

            // Convert to ONE clean word
            return text
                    .trim()
                    .split("\\s+")[0]
                    .replaceAll("[^a-zA-Z]", "");

        } catch (Exception e) {
            throw new IllegalArgumentException("AI response could not be processed");
        }
    }
}
