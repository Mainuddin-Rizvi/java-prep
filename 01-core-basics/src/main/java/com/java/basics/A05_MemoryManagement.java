package com.java.basics;

/**
 * ============================================
 * JAVA MEMORY MANAGEMENT - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. JVM Memory Areas:
 *    - STACK (per thread):
 *      * Local variables, method parameters
 *      * Primitive values stored directly
 *      * Object references (not objects themselves)
 *      * Stack frames for each method call
 *      * LIFO - Last In First Out
 *      * StackOverflowError if too deep recursion
 * 
 *    - HEAP (shared):
 *      * All objects live here
 *      * String Pool (since Java 7)
 *      * Managed by Garbage Collector
 *      * OutOfMemoryError if full
 * 
 *    - METASPACE (since Java 8, replaced PermGen):
 *      * Class metadata
 *      * Static variables
 *      * Method bytecode
 * 
 * 2. Garbage Collection:
 *    - Mark & Sweep algorithm
 *    - Objects with no references are eligible
 *    - System.gc() is just a suggestion!
 *    - finalize() is deprecated (Java 9+)
 * 
 * 3. Reference Types:
 *    - Strong Reference (default)
 *    - Weak Reference
 *    - Soft Reference
 *    - Phantom Reference
 */
public class A05_MemoryManagement {

    // Static variable - stored in Metaspace
    private static int staticCounter = 0;
    
    // Instance variable - stored in Heap (with object)
    private int instanceCounter = 0;

    public static void main(String[] args) {
        System.out.println("=== Java Memory Management ===\n");

        stackVsHeapDemo();
        passbyValueDemo();
        garbageCollectionDemo();
        memoryLeakPatternsDemo();
        referenceTypesDemo();
    }

    static void stackVsHeapDemo() {
        System.out.println("--- Stack vs Heap ---");
        
        // Primitive - value stored directly in stack
        int primitiveInStack = 42;
        
        // Object reference in stack, object in heap
        String stringRef = new String("Hello");  // Object in heap
        
        // Array reference in stack, array object in heap
        int[] arrayRef = new int[]{1, 2, 3};
        
        System.out.println("""
            Memory Layout:
            ┌─────────────────────────────────────┐
            │            STACK                    │
            │  ┌───────────────────────────────┐  │
            │  │ primitiveInStack = 42         │  │
            │  │ stringRef = 0x1234  ─────────────┼──┐
            │  │ arrayRef = 0x5678 ───────────────┼─┐│
            │  └───────────────────────────────┘  │ ││
            └─────────────────────────────────────┘ ││
                                                    ││
            ┌─────────────────────────────────────┐ ││
            │            HEAP                     │ ││
            │  ┌─────────────────────────────┐    │ ││
            │  │ 0x1234: String "Hello"      │◄───┼─┘│
            │  └─────────────────────────────┘    │  │
            │  ┌─────────────────────────────┐    │  │
            │  │ 0x5678: int[] {1, 2, 3}     │◄───┼──┘
            │  └─────────────────────────────┘    │
            └─────────────────────────────────────┘
        """);
        
        // Getting memory information
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory() / (1024 * 1024);
        long totalMemory = runtime.totalMemory() / (1024 * 1024);
        long freeMemory = runtime.freeMemory() / (1024 * 1024);
        
        System.out.println("Max Heap: " + maxMemory + " MB");
        System.out.println("Total Heap: " + totalMemory + " MB");
        System.out.println("Free Heap: " + freeMemory + " MB");
        System.out.println("Used Heap: " + (totalMemory - freeMemory) + " MB");
        System.out.println();
    }

    static void passbyValueDemo() {
        System.out.println("--- Java is ALWAYS Pass-by-Value ---");
        
        // Primitive - value is copied
        int x = 10;
        modifyPrimitive(x);
        System.out.println("After modifyPrimitive, x = " + x); // Still 10!
        
        // Object - reference VALUE is copied (not the object!)
        StringBuilder sb = new StringBuilder("Hello");
        modifyObject(sb);
        System.out.println("After modifyObject, sb = " + sb); // "Hello World"
        
        // But reassigning reference doesn't affect original
        String str = "Original";
        reassignReference(str);
        System.out.println("After reassignReference, str = " + str); // Still "Original"
        
        System.out.println("\nKey insight: Java passes the VALUE of the reference,");
        System.out.println("not the reference itself. That's why modifying the object");
        System.out.println("works, but reassigning the reference doesn't.\n");
    }

    static void modifyPrimitive(int value) {
        value = 999;  // Only modifies local copy
    }

    static void modifyObject(StringBuilder sb) {
        sb.append(" World");  // Modifies the actual object
    }

    static void reassignReference(String s) {
        s = "Modified";  // Only reassigns local reference copy
    }

    static void garbageCollectionDemo() {
        System.out.println("--- Garbage Collection ---");
        
        // Creating objects that become eligible for GC
        Object obj1 = new Object();  // Strong reference
        Object obj2 = new Object();
        Object obj3 = obj1;          // obj3 also references obj1's object
        
        System.out.println("Created 3 references to 2 objects");
        
        // Make obj1's object eligible for GC
        obj1 = null;
        // obj3 still references it, so NOT eligible yet!
        System.out.println("obj1 = null, but obj3 still holds reference");
        
        obj3 = null;
        // NOW it's eligible for GC
        System.out.println("obj3 = null, object is now eligible for GC");
        
        obj2 = null;
        System.out.println("obj2 = null, second object eligible for GC");
        
        // Suggest GC (just a suggestion, not guaranteed!)
        System.out.println("\nCalling System.gc() - just a suggestion!");
        System.gc();
        
        System.out.println("GC may or may not have run.\n");
    }

    static void memoryLeakPatternsDemo() {
        System.out.println("--- Common Memory Leak Patterns ---");
        
        System.out.println("""
        1. STATIC COLLECTIONS:
           static List<Object> cache = new ArrayList<>();
           // Objects in static collections live forever!
           
        2. UNCLOSED RESOURCES:
           InputStream is = new FileInputStream("file.txt");
           // If not closed, native memory may leak
           // Use try-with-resources!
           
        3. LISTENERS NOT REMOVED:
           button.addActionListener(this);
           // If 'this' is removed but listener isn't, leak!
           
        4. INNER CLASS HOLDING OUTER:
           class Outer {
               void method() {
                   new Runnable() {
                       // This anonymous class holds reference to Outer!
                   };
               }
           }
           
        5. THREAD LOCAL NOT CLEARED:
           ThreadLocal<Object> tl = new ThreadLocal<>();
           tl.set(largeObject);
           // Must call tl.remove() when done!
        """);
    }

    static void referenceTypesDemo() {
        System.out.println("--- Reference Types (java.lang.ref) ---");
        
        System.out.println("""
        1. STRONG REFERENCE (default):
           Object obj = new Object();
           // Won't be GC'd while reference exists
           
        2. SOFT REFERENCE:
           SoftReference<Object> soft = new SoftReference<>(obj);
           // GC'd only when memory is low
           // Good for caches
           
        3. WEAK REFERENCE:
           WeakReference<Object> weak = new WeakReference<>(obj);
           // GC'd at next collection if no strong refs
           // Used in WeakHashMap
           
        4. PHANTOM REFERENCE:
           PhantomReference<Object> phantom = 
               new PhantomReference<>(obj, queue);
           // For cleanup actions before object is GC'd
           // Replaced finalize()
           
        Example use case - WeakHashMap:
        Map<Key, Value> cache = new WeakHashMap<>();
        // Keys can be GC'd when no longer strongly referenced
        // Great for caches that shouldn't prevent GC
        """);
    }
}
