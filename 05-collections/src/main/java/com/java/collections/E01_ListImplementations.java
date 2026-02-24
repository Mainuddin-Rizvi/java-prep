package com.java.collections;

import java.util.*;

/**
 * ============================================
 * LIST IMPLEMENTATIONS - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. ArrayList:
 *    - Dynamic array (Object[])
 *    - Default capacity: 10
 *    - Grows by 50% when full (newCapacity = oldCapacity + oldCapacity >> 1)
 *    - Random access: O(1)
 *    - Insert/Delete: O(n) - shifts elements
 *    - Best for: frequent reads, infrequent modifications
 * 
 * 2. LinkedList:
 *    - Doubly-linked list (Node with prev/next)
 *    - No initial capacity needed
 *    - Random access: O(n) - must traverse
 *    - Insert/Delete at ends: O(1)
 *    - Insert/Delete at position: O(n) to find + O(1) to modify
 *    - Implements Deque - can be used as stack/queue
 *    - More memory per element (object + 2 pointers)
 * 
 * 3. Vector (legacy):
 *    - Synchronized ArrayList
 *    - Use Collections.synchronizedList() or CopyOnWriteArrayList instead
 * 
 * 4. CopyOnWriteArrayList:
 *    - Thread-safe via copy-on-write
 *    - Great for read-heavy, rare writes
 *    - Iteration never throws ConcurrentModificationException
 */
public class E01_ListImplementations {

    public static void main(String[] args) {
        System.out.println("=== List Implementations ===\n");

        arrayListInternalsDemo();
        linkedListDemo();
        listOperationsComparison();
        listCreationMethodsDemo();
    }

    static void arrayListInternalsDemo() {
        System.out.println("--- ArrayList Internals ---");
        
        // Default capacity is 10
        ArrayList<Integer> list = new ArrayList<>();
        System.out.println("Initial size: " + list.size()); // 0 (size != capacity)
        
        // With initial capacity (avoids resizing)
        ArrayList<Integer> sized = new ArrayList<>(100);
        
        // Demonstrating capacity growth
        ArrayList<String> names = new ArrayList<>();
        System.out.println("Adding elements and observing growth:");
        
        // ArrayList internal array grows: 10 -> 15 -> 22 -> 33 -> ...
        // Formula: newCapacity = oldCapacity + (oldCapacity >> 1)  // 50% growth
        
        // ensureCapacity - pre-allocate if you know size
        names.ensureCapacity(1000);  // Avoids multiple resizes
        
        // trimToSize - shrink internal array to current size
        for (int i = 0; i < 100; i++) names.add("name" + i);
        names.trimToSize();  // Free unused capacity
        
        // SubList returns a VIEW, not a copy!
        List<String> subList = names.subList(0, 10);
        System.out.println("SubList (view): " + subList);
        names.set(0, "MODIFIED");
        System.out.println("After modifying original: " + subList.get(0)); // MODIFIED
        
        System.out.println();
    }

    static void linkedListDemo() {
        System.out.println("--- LinkedList as Deque ---");
        
        LinkedList<String> deque = new LinkedList<>();
        
        // Stack operations (LIFO)
        deque.push("first");    // addFirst
        deque.push("second");
        deque.push("third");
        System.out.println("Stack (LIFO): " + deque);
        System.out.println("Pop: " + deque.pop());  // removeFirst
        
        // Queue operations (FIFO)
        LinkedList<String> queue = new LinkedList<>();
        queue.offer("first");   // addLast
        queue.offer("second");
        queue.offer("third");
        System.out.println("Queue (FIFO): " + queue);
        System.out.println("Poll: " + queue.poll());  // removeFirst
        
        // Peek vs Get
        System.out.println("peek(): " + queue.peek());    // Returns null if empty
        // System.out.println("getFirst(): " + emptyList.getFirst()); // Throws exception!
        
        // Double-ended operations
        LinkedList<Integer> doubly = new LinkedList<>(List.of(1, 2, 3));
        doubly.addFirst(0);
        doubly.addLast(4);
        System.out.println("Double-ended: " + doubly);
        
        System.out.println();
    }

    static void listOperationsComparison() {
        System.out.println("--- Performance Comparison ---");
        
        int size = 100000;
        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();
        
        // Add to end - both similar (ArrayList may resize)
        long start = System.nanoTime();
        for (int i = 0; i < size; i++) arrayList.add(i);
        long arrayAddTime = System.nanoTime() - start;
        
        start = System.nanoTime();
        for (int i = 0; i < size; i++) linkedList.add(i);
        long linkedAddTime = System.nanoTime() - start;
        
        System.out.println("Add " + size + " elements:");
        System.out.println("  ArrayList:  " + (arrayAddTime / 1_000_000) + " ms");
        System.out.println("  LinkedList: " + (linkedAddTime / 1_000_000) + " ms");
        
        // Random access - ArrayList wins
        start = System.nanoTime();
        for (int i = 0; i < 1000; i++) arrayList.get(size / 2);
        long arrayGetTime = System.nanoTime() - start;
        
        start = System.nanoTime();
        for (int i = 0; i < 1000; i++) linkedList.get(size / 2);
        long linkedGetTime = System.nanoTime() - start;
        
        System.out.println("Random access (1000 times):");
        System.out.println("  ArrayList:  " + (arrayGetTime / 1_000) + " μs");
        System.out.println("  LinkedList: " + (linkedGetTime / 1_000) + " μs");
        
        System.out.println("""
        
        Summary:
        ┌────────────────┬─────────────────┬─────────────────┐
        │   Operation    │   ArrayList     │   LinkedList    │
        ├────────────────┼─────────────────┼─────────────────┤
        │ get(index)     │     O(1)        │      O(n)       │
        │ add(end)       │     O(1)*       │      O(1)       │
        │ add(index)     │     O(n)        │      O(n)       │
        │ remove(index)  │     O(n)        │      O(n)       │
        │ contains()     │     O(n)        │      O(n)       │
        │ Memory/element │     Less        │      More       │
        └────────────────┴─────────────────┴─────────────────┘
        * Amortized O(1) - occasionally O(n) when resizing
        
        Use ArrayList by default. LinkedList only if:
        - Frequent add/remove at both ends (use as Deque)
        - Rarely access by index
        """);
    }

    static void listCreationMethodsDemo() {
        System.out.println("--- List Creation Methods ---");
        
        // Arrays.asList - fixed size, backed by array
        List<String> fixed = Arrays.asList("a", "b", "c");
        // fixed.add("d");  // UnsupportedOperationException!
        fixed.set(0, "A");  // OK - modification allowed
        System.out.println("Arrays.asList (fixed size): " + fixed);
        
        // List.of (Java 9+) - immutable
        List<String> immutable = List.of("x", "y", "z");
        // immutable.add("w");     // UnsupportedOperationException!
        // immutable.set(0, "X");  // UnsupportedOperationException!
        System.out.println("List.of (immutable): " + immutable);
        
        // Mutable copy
        List<String> mutable = new ArrayList<>(List.of("1", "2", "3"));
        mutable.add("4");  // OK
        System.out.println("Mutable copy: " + mutable);
        
        // Collections methods
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>(List.of("a", "b")));
        List<String> synchronized_ = Collections.synchronizedList(new ArrayList<>());
        List<String> singleton = Collections.singletonList("only");
        List<String> nCopies = Collections.nCopies(5, "repeat");
        
        System.out.println("nCopies: " + nCopies);
    }
}
