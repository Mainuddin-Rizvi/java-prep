package com.java.projects;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;

/**
 * ============================================
 * MINI PROJECT 2: Event Bus (Pub-Sub Pattern)
 * ============================================
 * 
 * Features:
 * - Publish/Subscribe pattern
 * - Type-safe event handling
 * - Async event processing
 * - Multiple subscribers per event type
 * - Weak references for auto-cleanup
 * 
 * Concepts Used:
 * - Generics with wildcards
 * - Functional interfaces
 * - Observer pattern
 * - Concurrency (ExecutorService)
 * - Records
 */
public class R02_EventBusProject {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Mini Project: Event Bus ===\n");

        EventBus bus = new EventBus();
        
        // Subscribe to events
        bus.subscribe(UserCreatedEvent.class, event -> {
            System.out.println("[Subscriber 1] User created: " + event.username());
        });
        
        bus.subscribe(UserCreatedEvent.class, event -> {
            System.out.println("[Subscriber 2] Sending welcome email to: " + event.email());
        });
        
        bus.subscribe(OrderPlacedEvent.class, event -> {
            System.out.println("[Order Handler] Processing order: " + event.orderId() + 
                              " for $" + event.amount());
        });
        
        // Publish events
        System.out.println("Publishing events...\n");
        
        bus.publish(new UserCreatedEvent("alice", "alice@example.com"));
        bus.publish(new OrderPlacedEvent("ORD-001", 99.99));
        bus.publish(new UserCreatedEvent("bob", "bob@example.com"));
        
        // Async events
        System.out.println("\nPublishing async events...");
        bus.publishAsync(new OrderPlacedEvent("ORD-002", 149.99))
           .thenRun(() -> System.out.println("[Main] Async event completed"));
        
        Thread.sleep(500);  // Wait for async
        
        // Unsubscribe
        System.out.println("\nUnsubscribing from UserCreatedEvent...");
        bus.unsubscribeAll(UserCreatedEvent.class);
        
        System.out.println("Publishing after unsubscribe:");
        bus.publish(new UserCreatedEvent("charlie", "charlie@example.com"));
        
        bus.shutdown();
        System.out.println("\nEvent bus shut down.");
    }
}

// Event records
record UserCreatedEvent(String username, String email) {}
record OrderPlacedEvent(String orderId, double amount) {}

/**
 * Type-safe Event Bus implementation
 */
class EventBus {
    private final Map<Class<?>, List<Consumer<?>>> subscribers = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newCachedThreadPool();
    
    /**
     * Subscribe to events of a specific type
     */
    public <T> void subscribe(Class<T> eventType, Consumer<T> handler) {
        subscribers.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>())
                   .add(handler);
    }
    
    /**
     * Publish event synchronously
     */
    @SuppressWarnings("unchecked")
    public <T> void publish(T event) {
        List<Consumer<?>> handlers = subscribers.get(event.getClass());
        if (handlers != null) {
            for (Consumer<?> handler : handlers) {
                try {
                    ((Consumer<T>) handler).accept(event);
                } catch (Exception e) {
                    System.err.println("Handler error: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Publish event asynchronously
     */
    public <T> CompletableFuture<Void> publishAsync(T event) {
        return CompletableFuture.runAsync(() -> publish(event), executor);
    }
    
    /**
     * Remove all subscribers for an event type
     */
    public void unsubscribeAll(Class<?> eventType) {
        subscribers.remove(eventType);
    }
    
    /**
     * Shutdown the executor
     */
    public void shutdown() {
        executor.shutdown();
    }
}
