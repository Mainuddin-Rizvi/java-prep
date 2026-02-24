package com.java.concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

/**
 * ============================================
 * LOCKS AND ATOMIC VARIABLES
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. ReentrantLock vs synchronized:
 *    - Can be interrupted while waiting
 *    - Can try to acquire without blocking
 *    - Can have multiple conditions
 *    - Must manually unlock (try-finally!)
 * 
 * 2. ReadWriteLock:
 *    - Multiple readers OR one writer
 *    - Better performance for read-heavy
 * 
 * 3. Atomic Variables:
 *    - Lock-free thread safety
 *    - Uses CAS (Compare-And-Swap)
 *    - Better performance than synchronized
 *    - AtomicInteger, AtomicLong, AtomicReference
 * 
 * 4. Semaphore:
 *    - Controls number of concurrent accesses
 *    - Like a pool of permits
 */
public class J02_LocksAndAtomic {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Locks and Atomic Variables ===\n");

        reentrantLockDemo();
        readWriteLockDemo();
        atomicVariablesDemo();
        semaphoreDemo();
        countDownLatchDemo();
        cyclicBarrierDemo();
    }

    static void reentrantLockDemo() throws InterruptedException {
        System.out.println("--- ReentrantLock ---");
        
        Lock lock = new ReentrantLock();
        
        // Basic usage
        lock.lock();
        try {
            System.out.println("Inside lock");
        } finally {
            lock.unlock();  // Always in finally!
        }
        
        // tryLock - non-blocking
        if (lock.tryLock()) {
            try {
                System.out.println("Acquired lock immediately");
            } finally {
                lock.unlock();
            }
        }
        
        // tryLock with timeout
        if (lock.tryLock(100, TimeUnit.MILLISECONDS)) {
            try {
                System.out.println("Acquired lock within timeout");
            } finally {
                lock.unlock();
            }
        }
        
        // Condition (replacement for wait/notify)
        ReentrantLock lockWithCondition = new ReentrantLock();
        Condition condition = lockWithCondition.newCondition();
        
        System.out.println("""
        
        ReentrantLock vs synchronized:
        ┌─────────────────────┬──────────────────┬───────────────────┐
        │     Feature         │  synchronized    │   ReentrantLock   │
        ├─────────────────────┼──────────────────┼───────────────────┤
        │ Auto unlock         │      Yes         │       No          │
        │ Interruptible       │      No          │      Yes          │
        │ Timed tryLock       │      No          │      Yes          │
        │ Multiple conditions │      No          │      Yes          │
        │ Fair ordering       │      No          │   Optional        │
        └─────────────────────┴──────────────────┴───────────────────┘
        """);
    }

    static void readWriteLockDemo() throws InterruptedException {
        System.out.println("--- ReadWriteLock ---");
        
        ReadWriteLock rwLock = new ReentrantReadWriteLock();
        Lock readLock = rwLock.readLock();
        Lock writeLock = rwLock.writeLock();
        
        // Multiple readers can acquire read lock simultaneously
        // Writer needs exclusive access
        
        SharedData data = new SharedData(rwLock);
        
        // Start readers and writer
        Thread reader1 = new Thread(() -> data.read("R1"), "Reader1");
        Thread reader2 = new Thread(() -> data.read("R2"), "Reader2");
        Thread writer = new Thread(() -> data.write(42), "Writer");
        
        reader1.start();
        reader2.start();
        writer.start();
        
        reader1.join();
        reader2.join();
        writer.join();
        
        System.out.println();
    }

    static void atomicVariablesDemo() throws InterruptedException {
        System.out.println("--- Atomic Variables ---");
        
        AtomicInteger atomicCounter = new AtomicInteger(0);
        
        // Create threads that increment
        Thread[] threads = new Thread[5];
        for (int i = 0; i < 5; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    atomicCounter.incrementAndGet();  // Atomic operation
                }
            });
            threads[i].start();
        }
        
        for (Thread t : threads) t.join();
        
        System.out.println("Expected: 5000, Actual: " + atomicCounter.get());
        
        // Atomic operations
        System.out.println("""
        
        Atomic Operations:
        - get(), set()
        - incrementAndGet(), getAndIncrement()
        - addAndGet(delta), getAndAdd(delta)
        - compareAndSet(expect, update)
        - updateAndGet(function)
        - accumulateAndGet(x, function)
        """);
        
        // Compare-And-Swap (CAS)
        AtomicInteger cas = new AtomicInteger(10);
        boolean success = cas.compareAndSet(10, 20);  // If 10, set to 20
        System.out.println("CAS success: " + success + ", value: " + cas.get());
        
        // LongAdder - better for high contention
        LongAdder adder = new LongAdder();
        adder.add(5);
        adder.increment();
        System.out.println("LongAdder sum: " + adder.sum());
        
        System.out.println();
    }

    static void semaphoreDemo() throws InterruptedException {
        System.out.println("--- Semaphore ---");
        
        // Semaphore with 3 permits (like connection pool)
        Semaphore semaphore = new Semaphore(3);
        
        for (int i = 0; i < 5; i++) {
            final int id = i;
            new Thread(() -> {
                try {
                    semaphore.acquire();  // Get permit
                    System.out.println("Task " + id + " acquired permit");
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    System.out.println("Task " + id + " releasing permit");
                    semaphore.release();  // Return permit
                }
            }).start();
        }
        
        Thread.sleep(500);
        System.out.println();
    }

    static void countDownLatchDemo() throws InterruptedException {
        System.out.println("--- CountDownLatch ---");
        
        // Wait for 3 tasks to complete before proceeding
        CountDownLatch latch = new CountDownLatch(3);
        
        for (int i = 0; i < 3; i++) {
            final int id = i;
            new Thread(() -> {
                try {
                    Thread.sleep(100 * (id + 1));
                    System.out.println("Task " + id + " completed");
                    latch.countDown();  // Decrease count
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
        
        System.out.println("Waiting for all tasks...");
        latch.await();  // Wait until count reaches 0
        System.out.println("All tasks completed!");
        System.out.println();
    }

    static void cyclicBarrierDemo() throws InterruptedException {
        System.out.println("--- CyclicBarrier ---");
        
        // Barrier for 3 threads, reusable
        CyclicBarrier barrier = new CyclicBarrier(3, () -> {
            System.out.println("Barrier action: All threads arrived!");
        });
        
        for (int i = 0; i < 3; i++) {
            final int id = i;
            new Thread(() -> {
                try {
                    System.out.println("Thread " + id + " phase 1 done");
                    barrier.await();  // Wait for all threads
                    
                    System.out.println("Thread " + id + " phase 2 done");
                    barrier.await();  // Barrier is reusable!
                    
                } catch (Exception e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
        
        Thread.sleep(500);
    }
}

// Helper class for ReadWriteLock demo
class SharedData {
    private int value;
    private final ReadWriteLock lock;
    
    public SharedData(ReadWriteLock lock) {
        this.lock = lock;
    }
    
    public void read(String reader) {
        lock.readLock().lock();
        try {
            System.out.println(reader + " reading: " + value);
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public void write(int newValue) {
        lock.writeLock().lock();
        try {
            System.out.println("Writing: " + newValue);
            this.value = newValue;
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.writeLock().unlock();
        }
    }
}
