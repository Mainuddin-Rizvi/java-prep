package com.java.threading;

/**
 * ============================================
 * MULTITHREADING - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Thread vs Process:
 *    - Process: independent execution unit, own memory space
 *    - Thread: lightweight, shares process memory
 *    - Java app = one process, multiple threads
 * 
 * 2. Creating Threads:
 *    - Extend Thread class (not preferred)
 *    - Implement Runnable (preferred)
 *    - Implement Callable (returns result)
 *    - Lambda expression (Java 8+)
 * 
 * 3. Thread Lifecycle:
 *    NEW → RUNNABLE → RUNNING → BLOCKED/WAITING → TERMINATED
 * 
 * 4. Thread Scheduler:
 *    - OS determines which thread runs
 *    - Cannot control execution order
 *    - Priority is just a hint
 * 
 * 5. Daemon Threads:
 *    - Background threads
 *    - JVM exits when only daemon threads remain
 *    - GC is a daemon thread
 */
public class I01_ThreadBasics {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Thread Basics ===\n");

        creatingThreadsDemo();
        threadLifecycleDemo();
        threadPropertiesDemo();
        daemonThreadDemo();
        joiningThreadsDemo();
    }

    static void creatingThreadsDemo() throws InterruptedException {
        System.out.println("--- Creating Threads ---");
        
        // Method 1: Extend Thread class (not recommended)
        Thread t1 = new MyThread();
        
        // Method 2: Implement Runnable (recommended)
        Thread t2 = new Thread(new MyRunnable());
        
        // Method 3: Anonymous class
        Thread t3 = new Thread(new Runnable() {
            @Override
            public void run() {
                System.out.println("Anonymous Runnable: " + Thread.currentThread().getName());
            }
        });
        
        // Method 4: Lambda (Java 8+) - most concise
        Thread t4 = new Thread(() -> {
            System.out.println("Lambda Runnable: " + Thread.currentThread().getName());
        });
        
        // Start threads (don't call run() directly!)
        t1.start();  // Starts new thread
        t2.start();
        t3.start();
        t4.start();
        
        // Wait for all to complete
        t1.join();
        t2.join();
        t3.join();
        t4.join();
        
        // WRONG: t1.run() - runs in current thread, not new thread!
        
        System.out.println();
    }

    static void threadLifecycleDemo() throws InterruptedException {
        System.out.println("--- Thread Lifecycle ---");
        
        Thread t = new Thread(() -> {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
        
        System.out.println("After creation: " + t.getState());  // NEW
        
        t.start();
        System.out.println("After start(): " + t.getState());   // RUNNABLE
        
        Thread.sleep(50);
        System.out.println("During sleep: " + t.getState());    // TIMED_WAITING
        
        t.join();
        System.out.println("After completion: " + t.getState()); // TERMINATED
        
        System.out.println("""
        
        Thread States:
        NEW         - Created, not started
        RUNNABLE    - Ready to run or running
        BLOCKED     - Waiting to acquire lock
        WAITING     - Waiting indefinitely (wait(), join())
        TIMED_WAITING - Waiting with timeout (sleep(), wait(timeout))
        TERMINATED  - Execution completed
        """);
    }

    static void threadPropertiesDemo() {
        System.out.println("--- Thread Properties ---");
        
        Thread current = Thread.currentThread();
        System.out.println("Current thread: " + current.getName());
        System.out.println("Priority: " + current.getPriority());
        System.out.println("Thread group: " + current.getThreadGroup().getName());
        
        Thread t = new Thread(() -> {}, "CustomNamedThread");
        t.setName("RenamedThread");
        t.setPriority(Thread.MAX_PRIORITY);  // 10 (1-10, 5 is normal)
        
        System.out.println("\nCustom thread:");
        System.out.println("Name: " + t.getName());
        System.out.println("Priority: " + t.getPriority());
        
        System.out.println("""
        
        Thread Priority:
        MIN_PRIORITY = 1
        NORM_PRIORITY = 5 (default)
        MAX_PRIORITY = 10
        
        Note: Priority is just a HINT to scheduler!
        """);
    }

    static void daemonThreadDemo() throws InterruptedException {
        System.out.println("--- Daemon Threads ---");
        
        Thread daemon = new Thread(() -> {
            while (true) {
                try {
                    System.out.println("  Daemon working...");
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        
        daemon.setDaemon(true);  // Must set BEFORE start()
        daemon.start();
        
        System.out.println("Is daemon: " + daemon.isDaemon());
        
        Thread.sleep(300);  // Let daemon run a bit
        
        // When main thread ends, daemon can be killed immediately
        System.out.println("Main ending - daemon will be killed");
        
        System.out.println("""
        
        Daemon Thread Facts:
        - setDaemon(true) before start()
        - JVM exits when only daemons remain
        - finally blocks may NOT execute!
        - Don't use for critical tasks
        - GC is a daemon thread
        """);
    }

    static void joiningThreadsDemo() throws InterruptedException {
        System.out.println("\n--- Joining Threads ---");
        
        Thread longTask = new Thread(() -> {
            try {
                System.out.println("Long task started");
                Thread.sleep(1000);
                System.out.println("Long task completed");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
        
        longTask.start();
        
        // Without join: main continues immediately
        // With join: main waits for longTask
        
        System.out.println("Waiting for long task (join)...");
        longTask.join();  // Wait indefinitely
        // longTask.join(500);  // Wait max 500ms
        
        System.out.println("Main continues after join");
        System.out.println("Long task alive? " + longTask.isAlive());
    }
}

// Method 1: Extending Thread
class MyThread extends Thread {
    @Override
    public void run() {
        System.out.println("MyThread extends Thread: " + getName());
    }
}

// Method 2: Implementing Runnable (preferred)
class MyRunnable implements Runnable {
    @Override
    public void run() {
        System.out.println("MyRunnable implements Runnable: " + 
            Thread.currentThread().getName());
    }
}
