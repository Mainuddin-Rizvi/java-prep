package com.java.threading;

import java.util.LinkedList;
import java.util.Queue;

/**
 * ============================================
 * WAIT/NOTIFY - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Inter-thread Communication:
 *    - wait(): releases lock, waits for notify
 *    - notify(): wakes up ONE waiting thread
 *    - notifyAll(): wakes up ALL waiting threads
 *    - Must be called from synchronized context!
 * 
 * 2. Why use wait/notify?
 *    - Efficient waiting (no CPU spinning)
 *    - Producer-Consumer pattern
 *    - Coordination between threads
 * 
 * 3. Spurious Wakeups:
 *    - Thread can wake without notify
 *    - Always use while loop, not if!
 * 
 * 4. wait() vs sleep():
 *    - wait(): releases lock, needs synchronized
 *    - sleep(): keeps lock, no synchronized needed
 */
public class I03_WaitNotify {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Wait/Notify ===\n");

        basicWaitNotifyDemo();
        producerConsumerDemo();
    }

    static void basicWaitNotifyDemo() throws InterruptedException {
        System.out.println("--- Basic wait/notify ---");
        
        Object lock = new Object();
        
        Thread waiter = new Thread(() -> {
            synchronized (lock) {
                try {
                    System.out.println("Waiter: waiting...");
                    lock.wait();  // Releases lock, waits for notify
                    System.out.println("Waiter: woken up!");
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        
        Thread notifier = new Thread(() -> {
            try {
                Thread.sleep(100);  // Ensure waiter is waiting
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            synchronized (lock) {
                System.out.println("Notifier: notifying...");
                lock.notify();  // Wakes up one waiting thread
            }
        });
        
        waiter.start();
        notifier.start();
        
        waiter.join();
        notifier.join();
        
        System.out.println("""
        
        Key Points:
        - wait()/notify() must be in synchronized block
        - Call on the same object used for synchronization
        - wait() releases the lock (sleep() doesn't!)
        - notify() wakes ONE, notifyAll() wakes ALL
        """);
    }

    static void producerConsumerDemo() throws InterruptedException {
        System.out.println("\n--- Producer-Consumer Pattern ---");
        
        BlockingQueue<Integer> queue = new BlockingQueue<>(5);
        
        Thread producer = new Thread(() -> {
            for (int i = 0; i < 10; i++) {
                try {
                    queue.put(i);
                    System.out.println("Produced: " + i + " (size: " + queue.size() + ")");
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }, "Producer");
        
        Thread consumer = new Thread(() -> {
            for (int i = 0; i < 10; i++) {
                try {
                    Thread.sleep(100);  // Consumer is slower
                    int value = queue.take();
                    System.out.println("Consumed: " + value + " (size: " + queue.size() + ")");
                } catch (InterruptedException e) {
                    break;
                }
            }
        }, "Consumer");
        
        producer.start();
        consumer.start();
        
        producer.join();
        consumer.join();
        
        System.out.println("\nProducer-Consumer completed");
    }
}

// Custom blocking queue using wait/notify
class BlockingQueue<T> {
    private final Queue<T> queue = new LinkedList<>();
    private final int capacity;
    
    public BlockingQueue(int capacity) {
        this.capacity = capacity;
    }
    
    public synchronized void put(T item) throws InterruptedException {
        // Use WHILE, not IF (spurious wakeups!)
        while (queue.size() >= capacity) {
            wait();  // Queue full, wait for consumer
        }
        queue.add(item);
        notifyAll();  // Notify waiting consumers
    }
    
    public synchronized T take() throws InterruptedException {
        // Use WHILE, not IF (spurious wakeups!)
        while (queue.isEmpty()) {
            wait();  // Queue empty, wait for producer
        }
        T item = queue.remove();
        notifyAll();  // Notify waiting producers
        return item;
    }
    
    public synchronized int size() {
        return queue.size();
    }
}
