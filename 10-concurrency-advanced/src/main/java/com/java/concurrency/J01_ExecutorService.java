package com.java.concurrency;

import java.util.concurrent.*;
import java.util.*;

/**
 * ============================================
 * EXECUTOR SERVICE - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Thread Pool Benefits:
 *    - Reuses threads (no creation overhead)
 *    - Controls max concurrent threads
 *    - Queue tasks when all threads busy
 *    - Clean shutdown handling
 * 
 * 2. Executor Types:
 *    - Fixed thread pool: fixed number of threads
 *    - Cached thread pool: grows/shrinks automatically
 *    - Single thread executor: one thread, ordered tasks
 *    - Scheduled executor: delayed/periodic tasks
 *    - Work-stealing pool: Fork/Join based (Java 8+)
 * 
 * 3. Callable vs Runnable:
 *    - Runnable: void run()
 *    - Callable: V call() throws Exception
 *    - Callable can return result and throw exception
 * 
 * 4. Future:
 *    - Represents async computation result
 *    - get() blocks until result ready
 *    - Can cancel task
 */
public class J01_ExecutorService {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Executor Service ===\n");

        fixedThreadPoolDemo();
        callableAndFutureDemo();
        invokeAllAndAnyDemo();
        scheduledExecutorDemo();
        completableFutureDemo();
    }

    static void fixedThreadPoolDemo() throws InterruptedException {
        System.out.println("--- Fixed Thread Pool ---");
        
        // Create pool with 3 threads
        ExecutorService executor = Executors.newFixedThreadPool(3);
        
        // Submit 5 tasks to 3-thread pool
        for (int i = 0; i < 5; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("Task " + taskId + " running on " + 
                    Thread.currentThread().getName());
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        // Proper shutdown
        executor.shutdown();  // No new tasks accepted
        executor.awaitTermination(5, TimeUnit.SECONDS);  // Wait for completion
        
        System.out.println("All tasks completed\n");
        
        // Alternative: shutdownNow() - interrupts running tasks, returns queued
    }

    static void callableAndFutureDemo() throws Exception {
        System.out.println("--- Callable and Future ---");
        
        ExecutorService executor = Executors.newFixedThreadPool(2);
        
        // Callable returns a value
        Callable<Integer> task = () -> {
            Thread.sleep(100);
            return 42;
        };
        
        Future<Integer> future = executor.submit(task);
        
        System.out.println("Task submitted, doing other work...");
        System.out.println("Is done? " + future.isDone());
        
        // get() blocks until result ready
        Integer result = future.get();  // Or get(timeout, unit)
        System.out.println("Result: " + result);
        System.out.println("Is done? " + future.isDone());
        
        // Future with exception
        Future<Integer> errorFuture = executor.submit(() -> {
            throw new RuntimeException("Task failed!");
        });
        
        try {
            errorFuture.get();
        } catch (ExecutionException e) {
            System.out.println("Caught exception: " + e.getCause().getMessage());
        }
        
        // Cancel a future
        Future<Integer> longTask = executor.submit(() -> {
            Thread.sleep(10000);
            return 100;
        });
        boolean cancelled = longTask.cancel(true);  // true = interrupt if running
        System.out.println("Cancelled: " + cancelled);
        
        executor.shutdown();
        System.out.println();
    }

    static void invokeAllAndAnyDemo() throws Exception {
        System.out.println("--- invokeAll and invokeAny ---");
        
        ExecutorService executor = Executors.newFixedThreadPool(3);
        
        List<Callable<String>> tasks = List.of(
            () -> { Thread.sleep(200); return "Task 1"; },
            () -> { Thread.sleep(100); return "Task 2"; },
            () -> { Thread.sleep(300); return "Task 3"; }
        );
        
        // invokeAll - wait for ALL tasks
        System.out.println("invokeAll:");
        List<Future<String>> futures = executor.invokeAll(tasks);
        for (Future<String> f : futures) {
            System.out.println("  " + f.get());
        }
        
        // invokeAny - return FIRST completed result
        System.out.println("invokeAny:");
        String first = executor.invokeAny(tasks);  // Returns fastest result
        System.out.println("  First completed: " + first);
        
        executor.shutdown();
        System.out.println();
    }

    static void scheduledExecutorDemo() throws Exception {
        System.out.println("--- Scheduled Executor ---");
        
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        
        // Schedule after delay
        ScheduledFuture<String> delayed = scheduler.schedule(
            () -> "Delayed result",
            100,
            TimeUnit.MILLISECONDS
        );
        System.out.println("Scheduled result: " + delayed.get());
        
        // Schedule at fixed rate (ignores execution time)
        scheduler.scheduleAtFixedRate(
            () -> System.out.println("  Fixed rate: " + System.currentTimeMillis() % 1000),
            0,      // Initial delay
            100,    // Period
            TimeUnit.MILLISECONDS
        );
        
        Thread.sleep(350);  // Let it run a few times
        
        scheduler.shutdown();
        System.out.println();
    }

    static void completableFutureDemo() throws Exception {
        System.out.println("--- CompletableFuture (Java 8+) ---");
        
        // Basic async execution
        CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
            sleep(100);
            return "Hello";
        });
        
        // Chain transformations
        CompletableFuture<String> transformed = future
            .thenApply(s -> s + " World")  // Transform result
            .thenApply(String::toUpperCase);
        
        System.out.println("Transformed: " + transformed.get());
        
        // Combine multiple futures
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {
            sleep(100);
            return "Hello";
        });
        
        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {
            sleep(150);
            return "World";
        });
        
        // thenCombine - when both complete
        CompletableFuture<String> combined = future1.thenCombine(
            future2, 
            (s1, s2) -> s1 + " " + s2
        );
        System.out.println("Combined: " + combined.get());
        
        // allOf - wait for all
        CompletableFuture<Void> allOf = CompletableFuture.allOf(future1, future2);
        
        // anyOf - complete when any completes
        CompletableFuture<Object> anyOf = CompletableFuture.anyOf(future1, future2);
        
        // Handle exceptions
        CompletableFuture<String> withError = CompletableFuture.supplyAsync(() -> {
            throw new RuntimeException("Oops!");
        }).exceptionally(e -> "Recovered from: " + e.getMessage());
        
        System.out.println("With error handling: " + withError.get());
        
        System.out.println("""
        
        CompletableFuture Key Methods:
        - supplyAsync(): run with result
        - runAsync(): run without result
        - thenApply(): transform result
        - thenAccept(): consume result
        - thenRun(): run after completion
        - thenCombine(): combine two futures
        - handle(): handle result or exception
        - exceptionally(): handle exception only
        """);
    }
    
    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) {}
    }
}
