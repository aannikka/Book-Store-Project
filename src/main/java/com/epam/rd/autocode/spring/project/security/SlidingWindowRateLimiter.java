package com.epam.rd.autocode.spring.project.security;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class SlidingWindowRateLimiter {

    private final int MAX_REQUESTS = 150;
    private final long WINDOW_SIZE_MILLISECONDS = 60_000;

    private final Map<String, Queue<Long>> userRequests = new ConcurrentHashMap<>();

    public boolean isAllowed(String userEmail) {
        long currentTime = System.currentTimeMillis();

        Queue<Long> timestamps = userRequests.computeIfAbsent(userEmail, smth -> new ConcurrentLinkedQueue<>());

        while (!timestamps.isEmpty() && (currentTime - timestamps.peek() > WINDOW_SIZE_MILLISECONDS)) {
            timestamps.poll();
        }

        if (timestamps.size() < MAX_REQUESTS) {
            timestamps.add(currentTime);
            return true;
        }

        return false;
    }
}