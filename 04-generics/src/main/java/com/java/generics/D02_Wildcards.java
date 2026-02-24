package com.java.generics;

import java.util.*;

/**
 * ============================================
 * WILDCARDS - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Unbounded Wildcard <?>:
 *    - Unknown type
 *    - Read-only (can only add null)
 *    - Useful when you don't care about type
 * 
 * 2. Upper Bounded <? extends T>:
 *    - Covariant - allows subtypes
 *    - PRODUCER - read from it (get)
 *    - Cannot add (except null) - compiler doesn't know exact type
 *    - List<? extends Number> can hold List<Integer>, List<Double>
 * 
 * 3. Lower Bounded <? super T>:
 *    - Contravariant - allows supertypes  
 *    - CONSUMER - write to it (add)
 *    - Read returns Object (compiler doesn't know exact type)
 *    - List<? super Integer> can hold List<Integer>, List<Number>, List<Object>
 * 
 * PECS Rule:
 * - Producer Extends (read from)
 * - Consumer Super (write to)
 */
public class D02_Wildcards {

    public static void main(String[] args) {
        System.out.println("=== Wildcards Deep Dive ===\n");

        unboundedWildcardDemo();
        upperBoundedDemo();
        lowerBoundedDemo();
        pecsDemo();
    }

    static void unboundedWildcardDemo() {
        System.out.println("--- Unbounded Wildcard <?> ---");
        
        // List<?> - list of unknown type
        List<String> strings = Arrays.asList("a", "b", "c");
        List<Integer> ints = Arrays.asList(1, 2, 3);
        
        printList(strings);
        printList(ints);
        
        // Can read as Object
        List<?> unknown = strings;
        Object first = unknown.get(0);  // OK - returns Object
        System.out.println("First element: " + first);
        
        // Cannot add (except null)
        // unknown.add("new");  // Compile error!
        // unknown.add(1);      // Compile error!
        // unknown.add(null);   // OK - null can be any type
        
        System.out.println();
    }
    
    static void printList(List<?> list) {
        System.out.print("List: ");
        for (Object item : list) {
            System.out.print(item + " ");
        }
        System.out.println();
    }

    static void upperBoundedDemo() {
        System.out.println("--- Upper Bounded <? extends T> (Covariance) ---");
        
        List<Integer> intList = Arrays.asList(1, 2, 3);
        List<Double> doubleList = Arrays.asList(1.1, 2.2, 3.3);
        
        // Both work with <? extends Number>
        System.out.println("Sum of integers: " + sumNumbers(intList));
        System.out.println("Sum of doubles: " + sumNumbers(doubleList));
        
        // Demonstrate reading works
        List<? extends Number> numbers = intList;
        Number n = numbers.get(0);  // OK - returns Number
        System.out.println("First number: " + n);
        
        // But cannot add!
        // numbers.add(10);      // Compile error!
        // numbers.add(3.14);    // Compile error!
        // Why? Because list could be List<Integer> where Double is invalid
        
        System.out.println("""
        
        <? extends Number> means:
        - Can hold List<Integer>, List<Double>, etc.
        - Can READ as Number (common parent)
        - CANNOT WRITE - compiler doesn't know actual type
        """);
    }
    
    static double sumNumbers(List<? extends Number> numbers) {
        double sum = 0;
        for (Number n : numbers) {
            sum += n.doubleValue();
        }
        return sum;
    }

    static void lowerBoundedDemo() {
        System.out.println("--- Lower Bounded <? super T> (Contravariance) ---");
        
        List<Object> objectList = new ArrayList<>();
        List<Number> numberList = new ArrayList<>();
        List<Integer> integerList = new ArrayList<>();
        
        // All can accept Integer
        addIntegers(objectList);
        addIntegers(numberList);
        addIntegers(integerList);
        
        System.out.println("Object list: " + objectList);
        System.out.println("Number list: " + numberList);
        System.out.println("Integer list: " + integerList);
        
        // Demonstrate writing works
        List<? super Integer> dest = numberList;
        dest.add(42);        // OK - Integer is valid
        dest.add(100);       // OK
        // dest.add(3.14);   // Compile error - Double is not Integer
        
        // Reading returns Object
        Object obj = dest.get(0);  // OK - but returns Object
        // Integer i = dest.get(0); // Compile error!
        
        System.out.println("""
        
        <? super Integer> means:
        - Can hold List<Integer>, List<Number>, List<Object>
        - Can WRITE Integers (they fit in all these lists)
        - READ returns Object (compiler doesn't know actual type)
        """);
    }
    
    static void addIntegers(List<? super Integer> list) {
        list.add(1);
        list.add(2);
        list.add(3);
    }

    static void pecsDemo() {
        System.out.println("--- PECS: Producer Extends, Consumer Super ---");
        
        // Source (PRODUCER) - we READ from it
        List<Integer> source = Arrays.asList(1, 2, 3, 4, 5);
        
        // Destination (CONSUMER) - we WRITE to it
        List<Number> destination = new ArrayList<>();
        
        // Copy method uses PECS correctly
        copy(source, destination);
        System.out.println("Copied: " + destination);
        
        // Another example: Collections.copy signature
        // static <T> void copy(List<? super T> dest, List<? extends T> src)
        //                      ^^^^^^^^^ consumer      ^^^^^^^^^ producer
        
        System.out.println("""
        
        PECS explained:
        ┌──────────────────────────────────────────────────────────┐
        │  When you GET values (producer) → use extends           │
        │  When you PUT values (consumer) → use super             │
        │                                                          │
        │  copy(source, dest):                                     │
        │    source = ? extends T (we read/get from it)            │
        │    dest = ? super T (we write/put to it)                 │
        └──────────────────────────────────────────────────────────┘
        
        Real-world examples:
        - Collections.copy(dest, src): dest=<? super T>, src=<? extends T>
        - Collections.sort(list, comparator): Comparator<? super T>
        - Stream.map(Function<? super T, ? extends R>)
        """);
    }
    
    static <T> void copy(List<? extends T> source, List<? super T> dest) {
        for (T item : source) {
            dest.add(item);
        }
    }
}
