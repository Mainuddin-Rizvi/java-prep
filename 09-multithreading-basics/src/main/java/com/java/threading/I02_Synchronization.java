package com.java.threading;

/**
 * ============================================
 * SYNCHRONIZATION - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Race Condition:
 *    - Multiple threads access shared data
 *    - At least one thread modifies
 *    - Result depends on execution order
 * 
 * 2. synchronized keyword:
 *    - Method level: entire method is critical section
 *    - Block level: specific code section is critical
 *    - Uses intrinsic lock (monitor) on object
 *    - Only ONE thread can hold lock at a time
 * 
 * 3. Locks:
 *    - Instance method: locks 'this' object
 *    - Static method: locks Class object
 *    - Block: locks specified object
 * 
 * 4. Visibility:
 *    - Without sync, changes may not be visible to other threads
 *    - synchronized ensures visibility (memory barrier)
 *    - volatile also ensures visibility
 */
public class I02_Synchronization {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Synchronization ===\n");

        raceConditionDemo();
        synchronizedMethodDemo();
        synchronizedBlockDemo();
        volatileDemo();
        deadlockDemo();
    }

    static void raceConditionDemo() throws InterruptedException {
        System.out.println("--- Race Condition (PROBLEM) ---");
        
        Counter unsafeCounter = new Counter();
        
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                unsafeCounter.increment();
            }
        });
        
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                unsafeCounter.increment();
            }
        });
        
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        
        System.out.println("Expected: 20000");
        System.out.println("Actual: " + unsafeCounter.getCount());
        System.out.println("Race condition causes incorrect result!\n");
    }

    static void synchronizedMethodDemo() throws InterruptedException {
        System.out.println("--- Synchronized Method (SOLUTION) ---");
        
        SafeCounter safeCounter = new SafeCounter();
        
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                safeCounter.increment();
            }
        });
        
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                safeCounter.increment();
            }
        });
        
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        
        System.out.println("Expected: 20000");
        System.out.println("Actual: " + safeCounter.getCount());
        System.out.println("Synchronized prevents race condition!\n");
    }

    static void synchronizedBlockDemo() {
        System.out.println("--- Synchronized Block ---");
        
        System.out.println("""
        // Synchronized method - locks 'this'
        public synchronized void method() {
            // entire method is critical section
        }
        
        // Equivalent synchronized block
        public void method() {
            synchronized(this) {
                // only this block is critical section
            }
        }
        
        // Lock on specific object
        Object lock = new Object();
        public void method() {
            synchronized(lock) {
                // code
            }
        }
        
        // Lock on Class (for static methods)
        public static synchronized void staticMethod() {
            // locks Counter.class
        }
        
        Why use block over method?
        - Lock only what needs protection
        - Better performance (less lock time)
        - Can use different locks for different data
        """);
    }

    static void volatileDemo() throws InterruptedException {
        System.out.println("--- volatile Keyword ---");
        
        VolatileExample example = new VolatileExample();
        
        Thread reader = new Thread(() -> {
            while (!example.isReady()) {
                // Waiting for ready flag
            }
            System.out.println("Reader: ready flag seen, number = " + example.getNumber());
        });
        
        Thread writer = new Thread(() -> {
            example.setNumber(42);
            example.setReady(true);
            System.out.println("Writer: set ready flag");
        });
        
        reader.start();
        Thread.sleep(100);  // Ensure reader starts first
        writer.start();
        
        reader.join();
        writer.join();
        
        System.out.println("""
        
        volatile:
        - Ensures visibility across threads
        - Reads always from main memory
        - Writes always to main memory
        - Does NOT ensure atomicity!
        - Use for flags, not for compound operations
        
        Use cases:
        - Stop flags
        - One writer, multiple readers
        - Double-checked locking (with sync)
        """);
    }

    static void deadlockDemo() {
        System.out.println("--- Deadlock (DANGER!) ---");
        
        System.out.println("""
        Deadlock Example (DO NOT RUN!):
        
        Object lock1 = new Object();
        Object lock2 = new Object();
        
        Thread A:
            synchronized(lock1) {
                // ... some work ...
                synchronized(lock2) {
                    // ...
                }
            }
        
        Thread B:
            synchronized(lock2) {
                // ... some work ...
                synchronized(lock1) {   // DEADLOCK! B holds lock2, waits for lock1
                    // ...              // A holds lock1, waits for lock2
                }
            }
        
        Deadlock Conditions (all must be true):
        1. Mutual Exclusion - only one thread can hold lock
        2. Hold and Wait - holding one, waiting for another
        3. No Preemption - can't force thread to release lock
        4. Circular Wait - A waits for B, B waits for A
        
        Prevention:
        - Always acquire locks in same order
        - Use tryLock() with timeout
        - Avoid nested locks
        - Use java.util.concurrent classes
        """);
    }
}

// Unsafe counter - race condition
class Counter {
    private int count = 0;
    
    public void increment() {
        count++;  // NOT atomic! Read-Modify-Write
    }
    
    public int getCount() {
        return count;
    }
}

// Safe counter - synchronized
class SafeCounter {
    private int count = 0;
    
    public synchronized void increment() {
        count++;  // Now atomic (within synchronized)
    }
    
    public synchronized int getCount() {
        return count;
    }
}

// Volatile example
class VolatileExample {
    private volatile boolean ready = false;  // volatile ensures visibility
    private int number = 0;  // Would benefit from volatile too
    
    public boolean isReady() { return ready; }
    public void setReady(boolean ready) { this.ready = ready; }
    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }
}
