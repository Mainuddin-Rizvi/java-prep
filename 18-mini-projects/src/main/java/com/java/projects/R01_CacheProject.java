package com.java.projects;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

/**
 * ============================================
 * MINI PROJECT 1: In-Memory Cache
 * ============================================
 * 
 * Features:
 * - Generic key-value storage
 * - TTL (time-to-live) expiration
 * - Thread-safe operations
 * - LRU eviction when capacity reached
 * - Statistics tracking
 * 
 * Concepts Used:
 * - Generics
 * - Concurrency (ConcurrentHashMap, locks)
 * - Java Time API
 * - Lambda expressions
 * - Optional
 */
public class R01_CacheProject {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Mini Project: In-Memory Cache ===\n");

        Cache<String, String> cache = new Cache<>(3, Duration.ofSeconds(5));
        
        // Basic operations
        cache.put("user:1", "Alice");
        cache.put("user:2", "Bob");
        cache.put("user:3", "Charlie");
        
        System.out.println("Get user:1: " + cache.get("user:1"));
        System.out.println("Get user:2: " + cache.get("user:2"));
        
        // Trigger LRU eviction
        cache.put("user:4", "David");  // Should evict user:3 (least recently used)
        
        System.out.println("After adding user:4 (capacity=3):");
        System.out.println("  user:1 exists: " + cache.get("user:1").isPresent());
        System.out.println("  user:3 exists: " + cache.get("user:3").isPresent());
        System.out.println("  user:4 exists: " + cache.get("user:4").isPresent());
        
        // Statistics
        System.out.println("\nCache stats: " + cache.getStats());
        
        // TTL expiration
        System.out.println("\nWaiting for TTL expiration (5 seconds)...");
        Thread.sleep(6000);
        
        System.out.println("After TTL:");
        System.out.println("  user:1 exists: " + cache.get("user:1").isPresent());
        System.out.println("Cache stats: " + cache.getStats());
    }
}

/**
 * Thread-safe LRU Cache with TTL support
 */
class Cache<K, V> {
    private final int maxSize;
    private final Duration ttl;
    private final Map<K, CacheEntry<V>> storage;
    private final LinkedHashMap<K, Long> accessOrder;  // For LRU
    private final CacheStats stats = new CacheStats();
    
    public Cache(int maxSize, Duration ttl) {
        this.maxSize = maxSize;
        this.ttl = ttl;
        this.storage = new ConcurrentHashMap<>();
        this.accessOrder = new LinkedHashMap<>(maxSize, 0.75f, true);  // access-order
    }
    
    public void put(K key, V value) {
        synchronized (accessOrder) {
            // Evict if at capacity
            if (storage.size() >= maxSize && !storage.containsKey(key)) {
                evictLRU();
            }
            
            storage.put(key, new CacheEntry<>(value, Instant.now().plus(ttl)));
            accessOrder.put(key, System.nanoTime());
        }
    }
    
    public Optional<V> get(K key) {
        CacheEntry<V> entry = storage.get(key);
        
        if (entry == null) {
            stats.recordMiss();
            return Optional.empty();
        }
        
        // Check TTL
        if (entry.isExpired()) {
            storage.remove(key);
            synchronized (accessOrder) {
                accessOrder.remove(key);
            }
            stats.recordMiss();
            stats.recordExpiration();
            return Optional.empty();
        }
        
        // Update access order
        synchronized (accessOrder) {
            accessOrder.put(key, System.nanoTime());
        }
        
        stats.recordHit();
        return Optional.of(entry.getValue());
    }
    
    public void remove(K key) {
        storage.remove(key);
        synchronized (accessOrder) {
            accessOrder.remove(key);
        }
    }
    
    public void clear() {
        storage.clear();
        synchronized (accessOrder) {
            accessOrder.clear();
        }
    }
    
    public int size() {
        return storage.size();
    }
    
    private void evictLRU() {
        // accessOrder maintains LRU order - first entry is least recently used
        K lruKey = accessOrder.keySet().iterator().next();
        storage.remove(lruKey);
        accessOrder.remove(lruKey);
        stats.recordEviction();
        System.out.println("  [Cache] Evicted: " + lruKey);
    }
    
    public CacheStats getStats() {
        return stats;
    }
}

class CacheEntry<V> {
    private final V value;
    private final Instant expiresAt;
    
    public CacheEntry(V value, Instant expiresAt) {
        this.value = value;
        this.expiresAt = expiresAt;
    }
    
    public V getValue() { return value; }
    public boolean isExpired() { return Instant.now().isAfter(expiresAt); }
}

class CacheStats {
    private long hits;
    private long misses;
    private long evictions;
    private long expirations;
    
    public synchronized void recordHit() { hits++; }
    public synchronized void recordMiss() { misses++; }
    public synchronized void recordEviction() { evictions++; }
    public synchronized void recordExpiration() { expirations++; }
    
    public synchronized double getHitRate() {
        long total = hits + misses;
        return total == 0 ? 0.0 : (double) hits / total;
    }
    
    @Override
    public synchronized String toString() {
        return String.format("hits=%d, misses=%d, evictions=%d, expirations=%d, hitRate=%.2f%%",
            hits, misses, evictions, expirations, getHitRate() * 100);
    }
}
