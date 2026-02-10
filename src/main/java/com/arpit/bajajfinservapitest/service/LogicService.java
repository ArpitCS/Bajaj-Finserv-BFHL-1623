package com.arpit.bajajfinservapitest.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LogicService {

    public Object process(String key, Object value) {

        return switch (key) {
            case "fibonacci" -> fibonacci((Integer) value);
            case "prime" -> primes((List<Integer>) value);
            case "lcm" -> lcm((List<Integer>) value);
            case "hcf" -> hcf((List<Integer>) value);
            case "AI" -> aiResponse((String) value);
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

    // Placeholder for now
    private String aiResponse(String question) {
        return "Mumbai"; // replace in next step
    }
}
