package com.java.basics;

import java.util.Arrays;

/**
 * ============================================
 * ARRAYS - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Memory Layout:
 *    - Array reference stored in STACK
 *    - Array object & elements stored in HEAP
 *    - Arrays are objects in Java (inherit from Object)
 *    - Fixed size once created (cannot resize)
 * 
 * 2. Multi-dimensional Arrays:
 *    - Actually "arrays of arrays"
 *    - Can be jagged (different row lengths)
 *    - Each dimension is a separate object in heap
 * 
 * 3. Array Covariance:
 *    - Object[] arr = new String[10]; // Allowed!
 *    - Can cause ArrayStoreException at runtime
 * 
 * 4. Array vs ArrayList:
 *    - Array: fixed size, faster, primitive support
 *    - ArrayList: dynamic size, only objects
 */
public class A04_ArraysDeepDive {

    public static void main(String[] args) {
        System.out.println("=== Arrays Deep Dive ===\n");

        arrayBasicsDemo();
        arrayMemoryDemo();
        multiDimensionalDemo();
        arrayCovarianceDemo();
        arrayUtilsDemo();
    }

    static void arrayBasicsDemo() {
        System.out.println("--- Array Basics ---");
        
        // Declaration & Initialization
        int[] arr1 = new int[5];              // All elements initialized to 0
        int[] arr2 = {1, 2, 3, 4, 5};          // Inline initialization
        int[] arr3 = new int[]{1, 2, 3};       // Anonymous array
        
        // Default values
        int[] intArr = new int[3];            // Default: 0
        boolean[] boolArr = new boolean[3];   // Default: false
        String[] strArr = new String[3];      // Default: null
        
        System.out.println("Default int[]: " + Arrays.toString(intArr));
        System.out.println("Default boolean[]: " + Arrays.toString(boolArr));
        System.out.println("Default String[]: " + Arrays.toString(strArr));
        
        // Array length is a field, not a method!
        System.out.println("Array length: " + arr2.length); // Not length()
        System.out.println();
    }

    static void arrayMemoryDemo() {
        System.out.println("--- Array Memory & References ---");
        
        // Arrays are objects - references copy, not values
        int[] original = {1, 2, 3};
        int[] copy = original;  // Both point to SAME array!
        
        copy[0] = 999;
        System.out.println("Modified copy[0] = 999");
        System.out.println("Original: " + Arrays.toString(original));
        System.out.println("Copy: " + Arrays.toString(copy));
        System.out.println("Same reference? " + (original == copy));
        
        // Proper copying
        int[] realCopy = Arrays.copyOf(original, original.length);
        realCopy[0] = 111;
        System.out.println("\nUsing Arrays.copyOf():");
        System.out.println("Original: " + Arrays.toString(original));
        System.out.println("Real copy: " + Arrays.toString(realCopy));
        
        // Clone also creates shallow copy
        int[] cloned = original.clone();
        System.out.println("Cloned: " + Arrays.toString(cloned));
        System.out.println("Clone same reference? " + (original == cloned));
        System.out.println();
    }

    static void multiDimensionalDemo() {
        System.out.println("--- Multi-dimensional Arrays ---");
        
        // 2D array - regular
        int[][] matrix = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
        };
        
        System.out.println("2D Array (matrix):");
        for (int[] row : matrix) {
            System.out.println("  " + Arrays.toString(row));
        }
        
        // Jagged array - irregular row lengths
        int[][] jagged = new int[3][];
        jagged[0] = new int[2];
        jagged[1] = new int[4];
        jagged[2] = new int[1];
        
        System.out.println("\nJagged array row lengths: " + 
            jagged[0].length + ", " + jagged[1].length + ", " + jagged[2].length);
        
        // 3D array
        int[][][] threeDim = new int[2][3][4];
        System.out.println("3D array dimensions: " + 
            threeDim.length + " x " + 
            threeDim[0].length + " x " + 
            threeDim[0][0].length);
        System.out.println();
    }

    static void arrayCovarianceDemo() {
        System.out.println("--- Array Covariance (Danger!) ---");
        
        // Array covariance allows this (compile-time OK)
        Object[] objects = new String[3];
        objects[0] = "Hello";  // OK - String is Object
        
        // But this throws ArrayStoreException at runtime!
        try {
            objects[1] = 123;  // Integer is Object, but array is String[]!
        } catch (ArrayStoreException e) {
            System.out.println("ArrayStoreException caught!");
            System.out.println("Cannot store Integer in String[]");
        }
        
        // This is why generics don't allow covariance
        // List<Object> list = new ArrayList<String>(); // Compile error!
        System.out.println();
    }

    static void arrayUtilsDemo() {
        System.out.println("--- java.util.Arrays Utilities ---");
        
        int[] numbers = {5, 2, 8, 1, 9, 3, 7, 4, 6};
        
        // Sorting
        int[] sorted = Arrays.copyOf(numbers, numbers.length);
        Arrays.sort(sorted);
        System.out.println("Original: " + Arrays.toString(numbers));
        System.out.println("Sorted:   " + Arrays.toString(sorted));
        
        // Binary search (array must be sorted!)
        int index = Arrays.binarySearch(sorted, 7);
        System.out.println("Binary search for 7: index " + index);
        
        // Fill array
        int[] filled = new int[5];
        Arrays.fill(filled, 42);
        System.out.println("Filled with 42: " + Arrays.toString(filled));
        
        // Compare arrays
        int[] arr1 = {1, 2, 3};
        int[] arr2 = {1, 2, 3};
        System.out.println("arr1 == arr2: " + (arr1 == arr2));           // false
        System.out.println("Arrays.equals: " + Arrays.equals(arr1, arr2)); // true
        
        // Deep equals for nested arrays
        int[][] nested1 = {{1, 2}, {3, 4}};
        int[][] nested2 = {{1, 2}, {3, 4}};
        System.out.println("Deep equals: " + Arrays.deepEquals(nested1, nested2));
        
        // Parallel sort (for large arrays - uses Fork/Join)
        int[] large = new int[1000];
        Arrays.setAll(large, i -> (int)(Math.random() * 1000));
        Arrays.parallelSort(large);
        System.out.println("Parallel sorted (first 10): " + 
            Arrays.toString(Arrays.copyOf(large, 10)));
        
        // Stream from array (Java 8+)
        int sum = Arrays.stream(numbers).sum();
        System.out.println("Sum using stream: " + sum);
    }
}
