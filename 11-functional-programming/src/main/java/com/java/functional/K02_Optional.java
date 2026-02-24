package com.java.functional;

import java.util.*;

/**
 * ============================================
 * OPTIONAL - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. What is Optional?
 *    - Container that may or may not hold a value
 *    - Alternative to null checks
 *    - Encourages explicit handling of absent values
 * 
 * 2. When to Use:
 *    - Return type for methods that might return null
 *    - DO NOT use for fields, parameters, or collections
 *    - DO NOT use Optional.get() without checking
 * 
 * 3. Best Practices:
 *    - Use orElse/orElseGet instead of get()
 *    - Use ifPresent() for actions
 *    - Use map/flatMap for transformations
 *    - Never return null Optional - return empty()
 */
public class K02_Optional {

    public static void main(String[] args) {
        System.out.println("=== Optional ===\n");

        creatingOptionalsDemo();
        accessingValueDemo();
        transformingOptionalsDemo();
        chainingOptionalsDemo();
        optionalBestPracticesDemo();
    }

    static void creatingOptionalsDemo() {
        System.out.println("--- Creating Optionals ---");
        
        // Create with value
        Optional<String> withValue = Optional.of("Hello");
        System.out.println("of('Hello'): " + withValue);
        
        // Create from nullable
        Optional<String> fromNull = Optional.ofNullable(null);
        Optional<String> fromValue = Optional.ofNullable("World");
        System.out.println("ofNullable(null): " + fromNull);
        System.out.println("ofNullable('World'): " + fromValue);
        
        // Create empty
        Optional<String> empty = Optional.empty();
        System.out.println("empty(): " + empty);
        
        // DANGER: of(null) throws NullPointerException!
        // Optional<String> bad = Optional.of(null);  // NPE!
        
        System.out.println();
    }

    static void accessingValueDemo() {
        System.out.println("--- Accessing Values ---");
        
        Optional<String> present = Optional.of("Hello");
        Optional<String> absent = Optional.empty();
        
        // isPresent() / isEmpty() (Java 11+)
        System.out.println("isPresent(): " + present.isPresent());
        System.out.println("isEmpty(): " + absent.isEmpty());  // Java 11+
        
        // get() - DANGEROUS! Throws if empty
        System.out.println("get(): " + present.get());
        // absent.get();  // NoSuchElementException!
        
        // orElse - provide default value (always evaluated!)
        System.out.println("orElse: " + absent.orElse("Default"));
        
        // orElseGet - lazy default (only evaluated if empty)
        System.out.println("orElseGet: " + absent.orElseGet(() -> "Lazy Default"));
        
        // orElseThrow (Java 10+ without supplier)
        try {
            absent.orElseThrow();  // NoSuchElementException
        } catch (NoSuchElementException e) {
            System.out.println("orElseThrow threw: " + e.getClass().getSimpleName());
        }
        
        // orElseThrow with custom exception
        try {
            absent.orElseThrow(() -> new IllegalStateException("Value missing!"));
        } catch (IllegalStateException e) {
            System.out.println("Custom throw: " + e.getMessage());
        }
        
        // ifPresent - action if value exists
        present.ifPresent(s -> System.out.println("ifPresent: " + s));
        
        // ifPresentOrElse (Java 9+)
        absent.ifPresentOrElse(
            s -> System.out.println("Present: " + s),
            () -> System.out.println("ifPresentOrElse: empty!")
        );
        
        System.out.println();
    }

    static void transformingOptionalsDemo() {
        System.out.println("--- Transforming Optionals ---");
        
        Optional<String> name = Optional.of("john");
        
        // map - transform value if present
        Optional<String> upper = name.map(String::toUpperCase);
        System.out.println("map to upper: " + upper);
        
        Optional<Integer> length = name.map(String::length);
        System.out.println("map to length: " + length);
        
        // Empty optional stays empty after map
        Optional<String> empty = Optional.<String>empty().map(String::toUpperCase);
        System.out.println("map on empty: " + empty);
        
        // filter - keep value only if predicate matches
        Optional<String> filtered = name.filter(s -> s.startsWith("j"));
        System.out.println("filter (starts with j): " + filtered);
        
        Optional<String> filteredOut = name.filter(s -> s.startsWith("x"));
        System.out.println("filter (starts with x): " + filteredOut);
        
        // flatMap - when map returns Optional
        System.out.println("\nflatMap example:");
        Optional<User> user = findUser(1);
        
        // Wrong: map returns Optional<Optional<String>>
        Optional<Optional<String>> wrongEmail = user.map(u -> u.getEmail());
        System.out.println("map (nested optional): " + wrongEmail);
        
        // Right: flatMap flattens
        Optional<String> rightEmail = user.flatMap(u -> u.getEmail());
        System.out.println("flatMap (flat optional): " + rightEmail);
        
        System.out.println();
    }

    static void chainingOptionalsDemo() {
        System.out.println("--- Chaining Optionals ---");
        
        // Chain of map and filter
        Optional<String> result = Optional.of("  hello world  ")
            .map(String::trim)
            .filter(s -> s.length() > 5)
            .map(String::toUpperCase);
        
        System.out.println("Chained result: " + result);
        
        // or() - return alternative Optional if empty (Java 9+)
        Optional<String> primary = Optional.empty();
        Optional<String> backup = Optional.of("Backup Value");
        
        Optional<String> withOr = primary.or(() -> backup);
        System.out.println("or(): " + withOr);
        
        // stream() - convert to Stream (Java 9+)
        List<Optional<String>> optionals = List.of(
            Optional.of("A"),
            Optional.empty(),
            Optional.of("B"),
            Optional.empty()
        );
        
        List<String> values = optionals.stream()
            .flatMap(Optional::stream)  // Eliminates empties
            .toList();
        System.out.println("Flattened stream: " + values);
        
        System.out.println();
    }

    static void optionalBestPracticesDemo() {
        System.out.println("--- Optional Best Practices ---");
        
        System.out.println("""
        DO:
        ✓ Use as method return type
        ✓ Use orElse/orElseGet instead of get()
        ✓ Use ifPresent() for side effects
        ✓ Use map/filter for transformations
        ✓ Return Optional.empty() instead of null
        
        DON'T:
        ✗ Use Optional for class fields
        ✗ Use Optional as method parameter
        ✗ Use Optional for collections (return empty collection instead)
        ✗ Use Optional.get() without checking
        ✗ Use Optional.of(null) - use ofNullable()
        ✗ Return null instead of Optional.empty()
        
        PERFORMANCE NOTE:
        - Optional creates extra object
        - For primitives, use OptionalInt, OptionalLong, OptionalDouble
        - In hot paths, consider traditional null checks
        """);
        
        // Primitive optionals
        OptionalInt optInt = OptionalInt.of(42);
        OptionalDouble optDouble = OptionalDouble.empty();
        
        int value = optInt.orElse(0);
        System.out.println("OptionalInt: " + value);
    }
    
    static Optional<User> findUser(int id) {
        return Optional.of(new User(id, "john@example.com"));
    }
}

class User {
    private int id;
    private String email;
    
    public User(int id, String email) {
        this.id = id;
        this.email = email;
    }
    
    public Optional<String> getEmail() {
        return Optional.ofNullable(email);
    }
}
