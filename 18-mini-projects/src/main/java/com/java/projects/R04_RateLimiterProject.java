package com.java.projects;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.time.*;
import java.util.function.*;

/**
 * ============================================
 * MINI PROJECT 4: Rate Limiter
 * ============================================
 * 
 * Features:
 * - Token bucket algorithm
 * - Sliding window counter
 * - Thread-safe operations
 * - Multiple rate limit strategies
 * 
 * Concepts Used:
 * - Concurrency (AtomicLong, ScheduledExecutor)
 * - Strategy pattern
 * - Time API
 * - Functional interfaces
 */
public class R04_RateLimiterProject {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Mini Project: Rate Limiter ===\n");

        // Token Bucket - allows bursts
        System.out.println("--- Token Bucket Rate Limiter ---");
        RateLimiter tokenBucket = new TokenBucketLimiter(5, Duration.ofSeconds(1));
        
        System.out.println("Attempting 10 requests (limit: 5/sec):");
        for (int i = 1; i <= 10; i++) {
            boolean allowed = tokenBucket.tryAcquire();
            System.out.printf("  Request %d: %s%n", i, allowed ? "ALLOWED" : "REJECTED");
        }
        
        System.out.println("\nWaiting 1 second for token refill...");
        Thread.sleep(1100);
        
        System.out.println("After waiting:");
        for (int i = 1; i <= 3; i++) {
            boolean allowed = tokenBucket.tryAcquire();
            System.out.printf("  Request %d: %s%n", i, allowed ? "ALLOWED" : "REJECTED");
        }
        
        // Sliding Window
        System.out.println("\n--- Sliding Window Rate Limiter ---");
        RateLimiter slidingWindow = new SlidingWindowLimiter(3, Duration.ofSeconds(2));
        
        System.out.println("Attempting requests over time (limit: 3/2sec):");
        for (int i = 1; i <= 6; i++) {
            boolean allowed = slidingWindow.tryAcquire();
            System.out.printf("  Request %d at %s: %s%n", 
                i, LocalTime.now().truncatedTo(java.time.temporal.ChronoUnit.MILLIS), 
                allowed ? "ALLOWED" : "REJECTED");
            Thread.sleep(400);
        }
        
        // API Rate Limiter with different rules
        System.out.println("\n--- API Rate Limiter (per-key) ---");
        ApiRateLimiter apiLimiter = new ApiRateLimiter(2, Duration.ofSeconds(1));
        
        String[] users = {"user1", "user1", "user1", "user2", "user2"};
        for (String user : users) {
            boolean allowed = apiLimiter.tryAcquire(user);
            System.out.printf("  %s: %s%n", user, allowed ? "ALLOWED" : "RATE LIMITED");
        }
        
        tokenBucket.shutdown();
        slidingWindow.shutdown();
    }
}

interface RateLimiter {
    boolean tryAcquire();
    void shutdown();
}

/**
 * Token Bucket Algorithm
 * - Tokens are added at fixed rate
 * - Each request consumes a token
 * - Allows bursts up to bucket capacity
 */
class TokenBucketLimiter implements RateLimiter {
    private final int maxTokens;
    private final AtomicInteger availableTokens;
    private final ScheduledExecutorService refiller;
    
    public TokenBucketLimiter(int tokensPerPeriod, Duration period) {
        this.maxTokens = tokensPerPeriod;
        this.availableTokens = new AtomicInteger(tokensPerPeriod);
        
        // Refill tokens periodically
        this.refiller = Executors.newSingleThreadScheduledExecutor();
        refiller.scheduleAtFixedRate(
            () -> availableTokens.set(maxTokens),
            period.toMillis(),
            period.toMillis(),
            TimeUnit.MILLISECONDS
        );
    }
    
    @Override
    public boolean tryAcquire() {
        while (true) {
            int current = availableTokens.get();
            if (current <= 0) {
                return false;
            }
            if (availableTokens.compareAndSet(current, current - 1)) {
                return true;
            }
            // CAS failed, retry
        }
    }
    
    @Override
    public void shutdown() {
        refiller.shutdown();
    }
}

/**
 * Sliding Window Counter Algorithm
 * - Tracks timestamps of requests
 * - Counts requests in the sliding window
 * - More accurate than fixed window
 */
class SlidingWindowLimiter implements RateLimiter {
    private final int maxRequests;
    private final Duration windowSize;
    private final Queue<Instant> requestTimestamps = new ConcurrentLinkedQueue<>();
    private final ScheduledExecutorService cleaner;
    
    public SlidingWindowLimiter(int maxRequests, Duration windowSize) {
        this.maxRequests = maxRequests;
        this.windowSize = windowSize;
        
        // Periodically clean old timestamps
        this.cleaner = Executors.newSingleThreadScheduledExecutor();
        cleaner.scheduleAtFixedRate(this::cleanOldTimestamps, 
            windowSize.toMillis(), windowSize.toMillis() / 2, TimeUnit.MILLISECONDS);
    }
    
    @Override
    public synchronized boolean tryAcquire() {
        cleanOldTimestamps();
        
        if (requestTimestamps.size() >= maxRequests) {
            return false;
        }
        
        requestTimestamps.add(Instant.now());
        return true;
    }
    
    private void cleanOldTimestamps() {
        Instant cutoff = Instant.now().minus(windowSize);
        while (!requestTimestamps.isEmpty() && requestTimestamps.peek().isBefore(cutoff)) {
            requestTimestamps.poll();
        }
    }
    
    @Override
    public void shutdown() {
        cleaner.shutdown();
    }
}

/**
 * Per-key API Rate Limiter
 * - Maintains separate limits per API key/user
 * - Common for REST API rate limiting
 */
class ApiRateLimiter {
    private final Map<String, SlidingWindowLimiter> limiters = new ConcurrentHashMap<>();
    private final int maxRequests;
    private final Duration windowSize;
    
    public ApiRateLimiter(int maxRequests, Duration windowSize) {
        this.maxRequests = maxRequests;
        this.windowSize = windowSize;
    }
    
    public boolean tryAcquire(String key) {
        SlidingWindowLimiter limiter = limiters.computeIfAbsent(key, 
            k -> new SlidingWindowLimiter(maxRequests, windowSize));
        return limiter.tryAcquire();
    }
}
