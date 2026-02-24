package com.java.functional;

import java.util.*;
import java.util.function.*;

/**
 * ============================================
 * LAMBDA EXPRESSIONS - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. What is a Lambda?
 *    - Anonymous function (no name)
 *    - Shorthand for functional interface implementation
 *    - Not the same as anonymous class (different bytecode)
 * 
 * 2. Lambda Syntax:
 *    - (params) -> expression
 *    - (params) -> { statements; }
 *    - () -> expression (no params)
 *    - x -> expression (single param, no parens needed)
 * 
 * 3. Functional Interface:
 *    - Interface with exactly ONE abstract method
 *    - Can have default and static methods
 *    - @FunctionalInterface annotation (optional but recommended)
 * 
 * 4. Variable Capture:
 *    - Lambda can access "effectively final" variables
 *    - Cannot modify local variables (closure limitation)
 *    - 'this' refers to enclosing class (not lambda)
 */
public class K01_LambdaExpressions {

    public static void main(String[] args) {
        System.out.println("=== Lambda Expressions ===\n");

        lambdaSyntaxDemo();
        functionalInterfacesDemo();
        builtInFunctionalInterfacesDemo();
        variableCaptureDemo();
        methodReferencesDemo();
    }

    static void lambdaSyntaxDemo() {
        System.out.println("--- Lambda Syntax Variations ---");
        
        // Anonymous class (old way)
        Runnable r1 = new Runnable() {
            @Override
            public void run() {
                System.out.println("Anonymous class");
            }
        };
        
        // Lambda variations
        Runnable r2 = () -> System.out.println("Lambda - single expression");
        Runnable r3 = () -> {
            System.out.println("Lambda - block");
            System.out.println("with multiple statements");
        };
        
        // With parameters
        Comparator<String> comp1 = (String a, String b) -> a.compareTo(b);
        Comparator<String> comp2 = (a, b) -> a.compareTo(b);  // Type inference
        
        // Single parameter - no parentheses needed
        Consumer<String> printer = s -> System.out.println(s);
        
        // With return
        Function<String, Integer> length1 = s -> s.length();  // Expression
        Function<String, Integer> length2 = s -> {            // Block with return
            return s.length();
        };
        
        r1.run();
        r2.run();
        printer.accept("Hello Lambda!");
        
        System.out.println("Length of 'hello': " + length1.apply("hello"));
        System.out.println();
    }

    static void functionalInterfacesDemo() {
        System.out.println("--- Custom Functional Interfaces ---");
        
        // Custom functional interface
        Calculator add = (a, b) -> a + b;
        Calculator multiply = (a, b) -> a * b;
        
        System.out.println("5 + 3 = " + add.calculate(5, 3));
        System.out.println("5 * 3 = " + multiply.calculate(5, 3));
        
        // Functional interface with default method
        StringProcessor upper = s -> s.toUpperCase();
        System.out.println(upper.process("hello"));
        System.out.println(upper.processWithBrackets("hello"));  // Default method
        
        System.out.println();
    }

    static void builtInFunctionalInterfacesDemo() {
        System.out.println("--- Built-in Functional Interfaces ---");
        
        // Supplier<T> - () -> T (no input, returns output)
        Supplier<Double> randomSupplier = () -> Math.random();
        System.out.println("Random: " + randomSupplier.get());
        
        // Consumer<T> - T -> void (takes input, no output)
        Consumer<String> printer = s -> System.out.println("Consumed: " + s);
        printer.accept("test");
        
        // Consumer chaining
        Consumer<String> upper = s -> System.out.println("Upper: " + s.toUpperCase());
        printer.andThen(upper).accept("hello");
        
        // Function<T, R> - T -> R (input to output)
        Function<String, Integer> length = String::length;
        Function<Integer, Integer> doubled = n -> n * 2;
        System.out.println("Length Doubled: " + length.andThen(doubled).apply("hello"));
        
        // Predicate<T> - T -> boolean (test)
        Predicate<Integer> isPositive = n -> n > 0;
        Predicate<Integer> isEven = n -> n % 2 == 0;
        System.out.println("5 is positive: " + isPositive.test(5));
        System.out.println("4 is positive and even: " + isPositive.and(isEven).test(4));
        
        // BiFunction<T, U, R> - (T, U) -> R
        BiFunction<String, Integer, String> repeat = (s, n) -> s.repeat(n);
        System.out.println("Repeat: " + repeat.apply("ab", 3));
        
        // BiPredicate, BiConsumer similarly exist
        
        // Primitive specializations (avoid boxing)
        IntFunction<String> intToString = n -> "Number: " + n;
        ToIntFunction<String> toLength = String::length;
        IntPredicate positive = n -> n > 0;
        IntUnaryOperator doubler = n -> n * 2;
        
        System.out.println("""
        
        Key Functional Interfaces:
        ┌───────────────────┬──────────────────┬─────────────────┐
        │    Interface      │    Method        │   Signature     │
        ├───────────────────┼──────────────────┼─────────────────┤
        │ Supplier<T>       │ get()            │ () -> T         │
        │ Consumer<T>       │ accept(T)        │ T -> void       │
        │ Function<T,R>     │ apply(T)         │ T -> R          │
        │ Predicate<T>      │ test(T)          │ T -> boolean    │
        │ UnaryOperator<T>  │ apply(T)         │ T -> T          │
        │ BinaryOperator<T> │ apply(T,T)       │ (T,T) -> T      │
        │ BiFunction<T,U,R> │ apply(T,U)       │ (T,U) -> R      │
        └───────────────────┴──────────────────┴─────────────────┘
        """);
    }

    static void variableCaptureDemo() {
        System.out.println("--- Variable Capture ---");
        
        // Must be effectively final
        String prefix = "Hello ";  // Effectively final
        Consumer<String> greeter = name -> System.out.println(prefix + name);
        greeter.accept("World");
        
        // This would cause error:
        // prefix = "Hi "; // Error: local variable must be final or effectively final
        
        // Can access instance variables (through 'this')
        // 'this' in lambda refers to enclosing class, not lambda itself
        
        // Workaround: use array or AtomicInteger for mutable capture
        int[] counter = {0};  // Array is effectively final
        Runnable incrementer = () -> counter[0]++;
        incrementer.run();
        incrementer.run();
        System.out.println("Counter: " + counter[0]);
        
        System.out.println();
    }

    static void methodReferencesDemo() {
        System.out.println("--- Method References ---");
        
        // 1. Static method reference: ClassName::staticMethod
        Function<String, Integer> parseInt = Integer::parseInt;
        System.out.println("Parsed: " + parseInt.apply("42"));
        
        // 2. Instance method on parameter: ClassName::instanceMethod
        Function<String, String> toUpper = String::toUpperCase;
        System.out.println("Upper: " + toUpper.apply("hello"));
        
        // 3. Instance method on specific object: object::instanceMethod
        String base = "Hello, ";
        Function<String, String> greeter = base::concat;
        System.out.println("Concat: " + greeter.apply("World"));
        
        // 4. Constructor reference: ClassName::new
        Supplier<ArrayList<String>> listSupplier = ArrayList::new;
        Function<Integer, String[]> arrayCreator = String[]::new;
        
        List<String> list = listSupplier.get();
        String[] array = arrayCreator.apply(5);  // Creates String[5]
        
        System.out.println("""
        
        Method Reference Types:
        1. Static method:     Integer::parseInt
        2. Instance on param: String::toLowerCase
        3. Instance on object: myStr::concat
        4. Constructor:        ArrayList::new
        """);
    }
}

// Custom functional interface
@FunctionalInterface
interface Calculator {
    int calculate(int a, int b);
}

// Functional interface with default method
@FunctionalInterface
interface StringProcessor {
    String process(String s);
    
    default String processWithBrackets(String s) {
        return "[" + process(s) + "]";
    }
}
