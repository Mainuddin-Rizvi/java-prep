package com.java.generics;

import java.util.*;

/**
 * ============================================
 * GENERICS - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Type Erasure:
 *    - Generic type info exists only at compile time
 *    - At runtime, generics are erased to Object (or bound)
 *    - List<String> becomes just List at runtime
 *    - Cannot use instanceof with generics
 *    - Cannot create generic arrays (new T[10])
 * 
 * 2. Bounded Type Parameters:
 *    - <T extends Number>: T can be Number or subclass
 *    - <T extends Comparable<T>>: T must implement Comparable
 *    - <T extends A & B & C>: T must extend A AND implement B, C
 * 
 * 3. Wildcards:
 *    - ?: unknown type
 *    - ? extends T: upper bound (covariance) - read-only
 *    - ? super T: lower bound (contravariance) - write-only
 * 
 * PECS Rule:
 * Producer Extends, Consumer Super
 */
public class D01_GenericsBasics {

    public static void main(String[] args) {
        System.out.println("=== Generics Deep Dive ===\n");

        genericClassDemo();
        genericMethodDemo();
        typeErasureDemo();
        boundedTypeDemo();
    }

    static void genericClassDemo() {
        System.out.println("--- Generic Class ---");
        
        // Generic class with different types
        Box<String> stringBox = new Box<>("Hello");
        Box<Integer> intBox = new Box<>(42);
        Box<List<String>> listBox = new Box<>(Arrays.asList("a", "b"));
        
        System.out.println("String box: " + stringBox.getValue());
        System.out.println("Integer box: " + intBox.getValue());
        System.out.println("List box: " + listBox.getValue());
        
        // Multiple type parameters
        Pair<String, Integer> pair = new Pair<>("Age", 30);
        System.out.println("Pair: " + pair.getFirst() + " = " + pair.getSecond());
        
        // Diamond operator (Java 7+)
        Box<String> box = new Box<>("Diamond");  // Type inferred
        
        System.out.println();
    }

    static void genericMethodDemo() {
        System.out.println("--- Generic Method ---");
        
        // Generic method - type inferred from arguments
        String[] strings = {"one", "two", "three"};
        List<String> stringList = arrayToList(strings);
        System.out.println("String list: " + stringList);
        
        Integer[] ints = {1, 2, 3};
        List<Integer> intList = arrayToList(ints);
        System.out.println("Integer list: " + intList);
        
        // Explicit type specification (rarely needed)
        List<Number> numList = D01_GenericsBasics.<Number>arrayToList(new Number[]{1, 2.5, 3});
        System.out.println("Number list: " + numList);
        
        // Generic method with multiple type params
        Pair<String, Double> result = makePair("Pi", 3.14);
        System.out.println("Made pair: " + result);
        
        System.out.println();
    }
    
    // Generic method
    static <T> List<T> arrayToList(T[] array) {
        return new ArrayList<>(Arrays.asList(array));
    }
    
    // Generic method with multiple type parameters
    static <K, V> Pair<K, V> makePair(K key, V value) {
        return new Pair<>(key, value);
    }

    static void typeErasureDemo() {
        System.out.println("--- Type Erasure ---");
        
        List<String> stringList = new ArrayList<>();
        List<Integer> intList = new ArrayList<>();
        
        // At runtime, both are just ArrayList - generic type is erased!
        System.out.println("stringList class: " + stringList.getClass().getName());
        System.out.println("intList class: " + intList.getClass().getName());
        System.out.println("Same class? " + (stringList.getClass() == intList.getClass()));
        
        // Cannot use instanceof with generic type
        // if (stringList instanceof ArrayList<String>) // Compile error!
        if (stringList instanceof ArrayList<?>) {  // OK with unbounded wildcard
            System.out.println("stringList is an ArrayList");
        }
        
        // Cannot create generic array
        // T[] array = new T[10]; // Compile error!
        // List<String>[] listArray = new ArrayList<String>[10]; // Compile error!
        
        // Workaround: create Object array and cast (but unsafe)
        @SuppressWarnings("unchecked")
        List<String>[] listArray = (List<String>[]) new ArrayList<?>[10];
        
        System.out.println("""
        
        Type Erasure means:
        - Cannot: new T() or new T[]
        - Cannot: instanceof T
        - Cannot: T.class
        - List<String> and List<Integer> are same class at runtime
        """);
    }

    static void boundedTypeDemo() {
        System.out.println("--- Bounded Type Parameters ---");
        
        // Upper bound: T extends Number
        NumberBox<Integer> intBox = new NumberBox<>(42);
        NumberBox<Double> doubleBox = new NumberBox<>(3.14);
        // NumberBox<String> stringBox = new NumberBox<>("error"); // Compile error!
        
        System.out.println("Integer box doubled: " + intBox.doubleValue());
        System.out.println("Double box doubled: " + doubleBox.doubleValue());
        
        // Multiple bounds: T extends A & B & C
        // First bound can be class (must come first), rest must be interfaces
        // <T extends Number & Comparable<T> & Serializable>
        
        // Finding max with Comparable bound
        Integer max = findMax(Arrays.asList(3, 1, 4, 1, 5, 9, 2, 6));
        System.out.println("Max: " + max);
        
        System.out.println();
    }
    
    // Method with bounded type parameter
    static <T extends Comparable<T>> T findMax(List<T> list) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException("Empty list");
        }
        T max = list.get(0);
        for (T item : list) {
            if (item.compareTo(max) > 0) {
                max = item;
            }
        }
        return max;
    }
}

// Generic class
class Box<T> {
    private T value;
    
    public Box(T value) {
        this.value = value;
    }
    
    public T getValue() { return value; }
    public void setValue(T value) { this.value = value; }
    
    @Override
    public String toString() {
        return "Box[" + value + "]";
    }
}

// Generic class with multiple type parameters
class Pair<K, V> {
    private K first;
    private V second;
    
    public Pair(K first, V second) {
        this.first = first;
        this.second = second;
    }
    
    public K getFirst() { return first; }
    public V getSecond() { return second; }
    
    @Override
    public String toString() {
        return "Pair[" + first + ", " + second + "]";
    }
}

// Generic class with bounded type
class NumberBox<T extends Number> {
    private T value;
    
    public NumberBox(T value) {
        this.value = value;
    }
    
    public T getValue() { return value; }
    
    // Can call Number methods because of bound
    public double doubleValue() {
        return value.doubleValue() * 2;
    }
}
