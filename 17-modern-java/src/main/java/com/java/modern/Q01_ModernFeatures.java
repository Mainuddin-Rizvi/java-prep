package com.java.modern;

import java.util.*;

/**
 * ============================================
 * MODERN JAVA FEATURES (10-17) - Behind The Scenes
 * ============================================
 * 
 * Java 10: var (local variable type inference)
 * Java 11: var in lambdas, String methods, HTTP Client
 * Java 12: Switch expressions (preview)
 * Java 13: Text blocks (preview)
 * Java 14: Records (preview), Pattern matching instanceof (preview)
 * Java 15: Sealed classes (preview), Text blocks (standard)
 * Java 16: Records (standard), Pattern matching instanceof (standard)
 * Java 17: Sealed classes (standard), Pattern matching switch (preview)
 */
public class Q01_ModernFeatures {

    public static void main(String[] args) {
        System.out.println("=== Modern Java Features ===\n");

        varDemo();
        switchExpressionsDemo();
        textBlocksDemo();
        recordsDemo();
        sealedClassesDemo();
        patternMatchingDemo();
    }

    static void varDemo() {
        System.out.println("--- var (Java 10) ---");
        
        // var infers type at compile time
        var number = 42;           // int
        var text = "Hello";        // String
        var list = new ArrayList<String>();  // ArrayList<String>
        var map = Map.of("a", 1, "b", 2);    // Map<String, Integer>
        
        System.out.println("number type: " + ((Object) number).getClass().getSimpleName());
        System.out.println("text type: " + text.getClass().getSimpleName());
        System.out.println("list type: " + list.getClass().getSimpleName());
        
        // var in for loops
        for (var entry : map.entrySet()) {
            System.out.println("  " + entry.getKey() + " = " + entry.getValue());
        }
        
        // var in try-with-resources
        // try (var stream = new FileInputStream("file.txt")) { ... }
        
        // Java 11: var in lambdas (to add annotations)
        // (@NotNull var x, var y) -> x + y
        
        System.out.println("""
        
        var Rules:
        ✓ Local variables only (not fields, parameters)
        ✓ Must have initializer
        ✓ Not for null (var x = null; // error)
        ✓ Not for array initializers (var a = {1,2,3}; // error)
        ✓ Not for method return types
        """);
    }

    static void switchExpressionsDemo() {
        System.out.println("--- Switch Expressions (Java 14) ---");
        
        String day = "MONDAY";
        
        // Old switch (statement)
        int numLettersOld;
        switch (day) {
            case "MONDAY":
            case "FRIDAY":
            case "SUNDAY":
                numLettersOld = 6;
                break;
            case "TUESDAY":
                numLettersOld = 7;
                break;
            default:
                numLettersOld = -1;
        }
        
        // New switch expression with arrow
        int numLetters = switch (day) {
            case "MONDAY", "FRIDAY", "SUNDAY" -> 6;
            case "TUESDAY" -> 7;
            case "THURSDAY", "SATURDAY" -> 8;
            case "WEDNESDAY" -> 9;
            default -> -1;
        };
        System.out.println("Letters in " + day + ": " + numLetters);
        
        // Switch expression with yield (for blocks)
        String result = switch (day) {
            case "MONDAY" -> "Start of week";
            case "FRIDAY" -> {
                System.out.println("  (Calculating...)");
                yield "Almost weekend!";  // yield for blocks
            }
            default -> "Regular day";
        };
        System.out.println("Result: " + result);
        
        // Exhaustiveness - must cover all cases
        enum Status { PENDING, APPROVED, REJECTED }
        Status status = Status.PENDING;
        
        String message = switch (status) {
            case PENDING -> "Waiting";
            case APPROVED -> "Done";
            case REJECTED -> "Failed";
            // No default needed - all enum values covered
        };
        System.out.println("Status: " + message);
        
        System.out.println();
    }

    static void textBlocksDemo() {
        System.out.println("--- Text Blocks (Java 15) ---");
        
        // Old way
        String htmlOld = "<html>\n" +
                        "    <body>\n" +
                        "        <p>Hello</p>\n" +
                        "    </body>\n" +
                        "</html>";
        
        // Text block
        String html = """
                <html>
                    <body>
                        <p>Hello</p>
                    </body>
                </html>
                """;
        
        System.out.println(html);
        
        // JSON example
        String json = """
                {
                    "name": "John",
                    "age": 30,
                    "city": "NYC"
                }
                """;
        System.out.println("JSON:\n" + json);
        
        // SQL example
        String sql = """
                SELECT id, name, email
                FROM users
                WHERE status = 'ACTIVE'
                ORDER BY name
                """;
        
        // With string interpolation (use formatted)
        String name = "World";
        String greeting = """
                Hello, %s!
                Welcome to Java text blocks.
                """.formatted(name);
        System.out.println(greeting);
        
        // Escape sequences
        String escapes = """
                Line ending with space:\s
                Continued line \
                on same line
                Tab:\there
                """;
        System.out.println("Escapes:\n" + escapes);
        
        System.out.println();
    }

    static void recordsDemo() {
        System.out.println("--- Records (Java 16) ---");
        
        // Record = immutable data class
        record Point(int x, int y) {}
        
        Point p1 = new Point(3, 4);
        Point p2 = new Point(3, 4);
        
        System.out.println("Point: " + p1);
        System.out.println("x = " + p1.x() + ", y = " + p1.y());
        System.out.println("Equals: " + p1.equals(p2));
        System.out.println("HashCode: " + p1.hashCode());
        
        // Record with custom constructor
        record Range(int start, int end) {
            // Compact constructor (validation)
            public Range {
                if (start > end) {
                    throw new IllegalArgumentException("start > end");
                }
            }
            
            // Custom method
            public int length() {
                return end - start;
            }
            
            // Static factory
            public static Range ofLength(int start, int length) {
                return new Range(start, start + length);
            }
        }
        
        Range r = Range.ofLength(0, 10);
        System.out.println("Range: " + r + ", length: " + r.length());
        
        // Local record (defined in method)
        record Pair<T, U>(T first, U second) {}
        Pair<String, Integer> pair = new Pair<>("age", 25);
        System.out.println("Pair: " + pair);
        
        System.out.println("""
        
        Records automatically provide:
        ✓ Final fields for all components
        ✓ Public accessor methods (x(), y())
        ✓ equals() using all fields
        ✓ hashCode() using all fields
        ✓ toString() with all fields
        ✓ Constructor with all parameters
        
        Records cannot:
        ✗ Extend other classes (implicitly extend Record)
        ✗ Have instance fields other than components
        ✗ Be abstract
        """);
    }

    static void sealedClassesDemo() {
        System.out.println("--- Sealed Classes (Java 17) ---");
        
        Shape circle = new Circle(5);
        Shape rect = new Rectangle(3, 4);
        
        System.out.println("Circle area: " + circle.area());
        System.out.println("Rectangle area: " + rect.area());
        
        System.out.println("""
        
        Sealed class example:
        ```java
        public sealed class Shape 
            permits Circle, Rectangle, Square {
            abstract double area();
        }
        
        public final class Circle extends Shape { ... }
        public final class Rectangle extends Shape { ... }
        public non-sealed class Square extends Shape { ... }
        ```
        
        Modifiers for subclasses:
        - final: Cannot be extended further
        - sealed: Must specify its own permits
        - non-sealed: Open for extension (breaks sealing)
        """);
    }

    static void patternMatchingDemo() {
        System.out.println("--- Pattern Matching ---");
        
        // Pattern matching for instanceof (Java 16)
        Object obj = "Hello";
        
        // Old way
        if (obj instanceof String) {
            String s = (String) obj;
            System.out.println("Old way: " + s.length());
        }
        
        // New way with pattern variable
        if (obj instanceof String s) {
            System.out.println("New way: " + s.length());  // s already cast
        }
        
        // Pattern in conditions
        if (obj instanceof String s && s.length() > 3) {
            System.out.println("Long string: " + s);
        }
        
        // Pattern matching in switch (Java 17 preview, stable in 21)
        String result = formatObject(42);
        System.out.println("Formatted int: " + result);
        
        result = formatObject("hello");
        System.out.println("Formatted string: " + result);
        
        result = formatObject(List.of(1, 2, 3));
        System.out.println("Formatted list: " + result);
        
        // Record patterns (Java 21)
        // With records, you can deconstruct:
        // if (obj instanceof Point(int x, int y)) { ... }
        
        System.out.println("""
        
        Pattern Matching Evolution:
        Java 16: instanceof patterns
        Java 17: switch patterns (preview)
        Java 19: Record patterns (preview)
        Java 21: Record patterns (standard), switch patterns (standard)
        """);
    }
    
    static String formatObject(Object obj) {
        // Note: Full pattern matching switch is stable in Java 21
        // This shows the concept using instanceof
        if (obj instanceof Integer i) {
            return "Integer: " + i;
        } else if (obj instanceof String s) {
            return "String of length " + s.length() + ": " + s;
        } else if (obj instanceof List<?> list) {
            return "List with " + list.size() + " elements";
        } else if (obj == null) {
            return "null value";
        }
        return "Unknown: " + obj.getClass().getSimpleName();
    }
}

// Sealed class example
sealed abstract class Shape permits Circle, Rectangle {
    abstract double area();
}

final class Circle extends Shape {
    private final double radius;
    
    public Circle(double radius) {
        this.radius = radius;
    }
    
    @Override
    double area() {
        return Math.PI * radius * radius;
    }
}

final class Rectangle extends Shape {
    private final double width, height;
    
    public Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
    }
    
    @Override
    double area() {
        return width * height;
    }
}
