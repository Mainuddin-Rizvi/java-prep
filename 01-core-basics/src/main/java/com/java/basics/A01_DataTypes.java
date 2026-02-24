package com.java.basics;

/**
 * ============================================
 * JAVA DATA TYPES - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Primitive Types (stored in STACK memory):
 *    - byte (1 byte)  : -128 to 127
 *    - short (2 bytes): -32,768 to 32,767
 *    - int (4 bytes)  : -2^31 to 2^31-1
 *    - long (8 bytes) : -2^63 to 2^63-1
 *    - float (4 bytes): ~7 decimal digits precision
 *    - double (8 bytes): ~15 decimal digits precision
 *    - char (2 bytes) : Unicode character (0 to 65,535)
 *    - boolean        : true/false (JVM dependent size)
 * 
 * 2. Reference Types (reference in STACK, object in HEAP):
 *    - Classes, Interfaces, Arrays, Enums
 *    - String (immutable, stored in String Pool)
 * 
 * 3. Wrapper Classes & Autoboxing:
 *    - Integer, Long, Double, etc.
 *    - Autoboxing: primitive -> Wrapper (automatic)
 *    - Unboxing: Wrapper -> primitive (automatic)
 *    - Integer Cache: -128 to 127 are cached!
 */
public class A01_DataTypes {

    public static void main(String[] args) {
        System.out.println("=== Data Types Practice ===\n");

        // ==========================================
        // 1. PRIMITIVE TYPES
        // ==========================================
        primitiveTypesDemo();

        // ==========================================
        // 2. TYPE CASTING
        // ==========================================
        typeCastingDemo();

        // ==========================================
        // 3. WRAPPER CLASSES & CACHING
        // ==========================================
        wrapperClassesDemo();

        // ==========================================
        // 4. STRING POOL INTERNALS
        // ==========================================
        stringPoolDemo();
    }

    static void primitiveTypesDemo() {
        System.out.println("--- Primitive Types ---");
        
        // Integer literals
        int decimal = 100;
        int binary = 0b1100100;      // Binary literal (Java 7+)
        int octal = 0144;            // Octal literal
        int hex = 0x64;              // Hexadecimal
        int withUnderscore = 1_000_000; // Underscore for readability (Java 7+)
        
        System.out.println("Same value different literals: " + 
            (decimal == binary && binary == octal && octal == hex));

        // Floating point precision issue - IMPORTANT!
        double result = 0.1 + 0.2;
        System.out.println("0.1 + 0.2 = " + result); // Not exactly 0.3!
        System.out.println("0.1 + 0.2 == 0.3? " + (result == 0.3)); // false!
        
        // Use BigDecimal for precise decimal calculations
        System.out.println();
    }

    static void typeCastingDemo() {
        System.out.println("--- Type Casting ---");
        
        // Widening (implicit) - no data loss
        int intVal = 100;
        long longVal = intVal;    // int -> long (automatic)
        double doubleVal = longVal; // long -> double (automatic)
        
        // Narrowing (explicit) - possible data loss
        double d = 129.99;
        int i = (int) d;          // Truncates decimal part
        byte b = (byte) i;        // Overflow! 129 -> -127
        
        System.out.println("double 129.99 -> int: " + i);
        System.out.println("int 129 -> byte: " + b + " (overflow!)");
        
        // char to int
        char c = 'A';
        int ascii = c;            // Widening: 65
        System.out.println("char 'A' as int: " + ascii);
        System.out.println();
    }

    static void wrapperClassesDemo() {
        System.out.println("--- Wrapper Classes & Integer Cache ---");
        
        // Autoboxing & Unboxing
        Integer boxed = 100;      // Autoboxing: int -> Integer
        int unboxed = boxed;      // Unboxing: Integer -> int
        
        // INTEGER CACHE: -128 to 127 are cached!
        Integer a = 127;
        Integer b = 127;
        Integer c = 128;
        Integer d = 128;
        
        System.out.println("127 == 127 (cached): " + (a == b));  // true (same object)
        System.out.println("128 == 128 (not cached): " + (c == d)); // false (different objects)
        System.out.println("128.equals(128): " + c.equals(d));   // true (value comparison)
        
        // Always use .equals() for wrapper comparison!
        
        // NullPointerException trap with unboxing
        Integer nullInt = null;
        // int trap = nullInt; // NullPointerException!
        System.out.println();
    }

    static void stringPoolDemo() {
        System.out.println("--- String Pool Internals ---");
        
        // String literals go to String Pool (in Heap's Metaspace since Java 7+)
        String s1 = "Hello";
        String s2 = "Hello";
        String s3 = new String("Hello");  // Creates new object in Heap
        String s4 = s3.intern();          // Returns reference from pool
        
        System.out.println("s1 == s2 (both from pool): " + (s1 == s2));       // true
        System.out.println("s1 == s3 (s3 is new object): " + (s1 == s3));     // false
        System.out.println("s1 == s4 (s4 is interned): " + (s1 == s4));       // true
        
        // String immutability demonstration
        String original = "Java";
        String modified = original.concat(" 17");
        System.out.println("Original unchanged: " + original);
        System.out.println("Modified is new: " + modified);
        System.out.println("Same reference? " + (original == modified)); // false
        
        // StringBuilder for mutable strings
        StringBuilder sb = new StringBuilder("Hello");
        sb.append(" World");  // Modifies same object
        System.out.println("StringBuilder result: " + sb);
    }
}
